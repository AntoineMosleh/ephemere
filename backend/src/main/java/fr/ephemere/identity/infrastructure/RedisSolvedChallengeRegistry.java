package fr.ephemere.identity.infrastructure;

import fr.ephemere.identity.application.port.SolvedChallengeRegistry;
import fr.ephemere.identity.domain.SolvedChallenge;
import java.time.Duration;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

/**
 * Solved challenges in Redis, without persistence (ADR 0003). One SET NX with an expiry marks a challenge
 * atomically: two simultaneous uses cannot both succeed, and no key outlives its challenge.
 * The key holds only the challenge signature, which contains no personal data.
 */
@Component
class RedisSolvedChallengeRegistry implements SolvedChallengeRegistry {

    private static final String KEY_PREFIX = "identity:anti-bot:solved:";

    private final StringRedisTemplate redis;

    RedisSolvedChallengeRegistry(StringRedisTemplate redis) {
        this.redis = redis;
    }

    @Override
    public boolean markUsed(SolvedChallenge challenge, Duration timeToLive) {
        return Boolean.TRUE.equals(redis.opsForValue().setIfAbsent(KEY_PREFIX + challenge.signature(), "", timeToLive));
    }
}
