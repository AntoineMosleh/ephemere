package fr.ephemere.identity.infrastructure;

import fr.ephemere.identity.application.port.RateLimiter;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.HexFormat;
import java.util.List;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Component;

/**
 * Fixed-window counter in Redis. One Lua script increments the counter and sets its expiry atomically:
 * separate INCR and EXPIRE calls could leave a counter without expiry, which would block its key forever.
 * If Redis fails, the exception propagates and nothing is sent: the limit fails closed.
 * Keys are stored as a SHA-256 hash, so that no e-mail address appears in Redis tools (MONITOR, SLOWLOG).
 */
@Component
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

    private final StringRedisTemplate redis;

    RedisRateLimiter(StringRedisTemplate redis) {
        this.redis = redis;
    }

    @Override
    public RateLimitDecision tryAcquire(String key, int maxRequests, Duration window) {
        List<?> result = redis.execute(COUNT_REQUEST, List.of(KEY_PREFIX + sha256(key)), String.valueOf(window.toMillis()));
        long count = (Long) result.get(0);
        if (count <= maxRequests) {
            return new RateLimitDecision.Allowed();
        }
        return new RateLimitDecision.Refused(roundUpToSeconds(Duration.ofMillis((Long) result.get(1))));
    }

    private static String sha256(String key) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(key.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("Every Java platform provides SHA-256", exception);
        }
    }

    /** Retry-After counts whole seconds: round up, so that a retry never comes too early. */
    private static Duration roundUpToSeconds(Duration timeLeft) {
        long seconds = Math.max(1, (timeLeft.toMillis() + 999) / 1000);
        return Duration.ofSeconds(seconds);
    }
}
