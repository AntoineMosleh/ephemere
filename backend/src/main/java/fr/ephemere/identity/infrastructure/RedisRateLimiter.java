package fr.ephemere.identity.infrastructure;

import fr.ephemere.identity.application.port.RateLimiter;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.time.Duration;
import java.util.HexFormat;
import java.util.List;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Component;

/**
 * Fixed-window counter in Redis. One Lua script increments the counter and sets its expiry atomically:
 * separate INCR and EXPIRE calls could leave a counter without expiry, which would block its key forever.
 * If Redis fails, the exception propagates and nothing is sent: the limit fails closed.
 * Keys are stored as an HMAC-SHA-256 with a secret, so that no e-mail or IP address appears in Redis tools
 * (MONITOR, SLOWLOG), nor can be found back by hashing every possible value.
 */
@Component
@EnableConfigurationProperties(RateLimitProperties.class)
class RedisRateLimiter implements RateLimiter {

    private static final String KEY_PREFIX = "identity:rate-limit:";

    /**
     * Returns the count in this window and the time left in the window, in milliseconds.
     * Raw {@code List}: Spring Data maps a Lua table to a list of {@code Long} and takes no generic type here.
     */
    @SuppressWarnings("rawtypes")
    private static final RedisScript<List> COUNT_REQUEST = RedisScript.of("""
            local count = redis.call('INCR', KEYS[1])
            if count == 1 then
              redis.call('PEXPIRE', KEYS[1], ARGV[1])
            end
            return {count, redis.call('PTTL', KEYS[1])}
            """, List.class);

    private static final String HMAC_ALGORITHM = "HmacSHA256";

    private final StringRedisTemplate redis;
    private final SecretKeySpec keySecret;

    RedisRateLimiter(StringRedisTemplate redis, RateLimitProperties properties) {
        this.redis = redis;
        this.keySecret = new SecretKeySpec(properties.keySecret().getBytes(StandardCharsets.UTF_8), HMAC_ALGORITHM);
    }

    @Override
    public RateLimitDecision tryAcquire(String key, int maxRequests, Duration window) {
        List<?> result = redis.execute(COUNT_REQUEST, List.of(KEY_PREFIX + hmac(key)), String.valueOf(window.toMillis()));
        long count = (Long) result.get(0);
        if (count <= maxRequests) {
            return new RateLimitDecision.Allowed();
        }
        return new RateLimitDecision.Refused(roundUpToSeconds(Duration.ofMillis((Long) result.get(1))));
    }

    private String hmac(String key) {
        try {
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            mac.init(keySecret);
            return HexFormat.of().formatHex(mac.doFinal(key.getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("Every Java platform provides HmacSHA256", exception);
        }
    }

    /** Retry-After counts whole seconds: round up, so that a retry never comes too early. */
    private static Duration roundUpToSeconds(Duration timeLeft) {
        long seconds = Math.max(1, (timeLeft.toMillis() + 999) / 1000);
        return Duration.ofSeconds(seconds);
    }
}
