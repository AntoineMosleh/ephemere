package fr.ephemere.identity.infrastructure;

import fr.ephemere.identity.application.port.MagicLinkStore;
import fr.ephemere.identity.domain.EmailAddress;
import fr.ephemere.identity.domain.MagicLinkTokenHash;
import java.time.Duration;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

/** Pending magic links in Redis (ADR 0003): Redis drops each one when its validity ends. */
@Component
class RedisMagicLinkStore implements MagicLinkStore {

    private static final String KEY_PREFIX = "identity:magic-link:";

    private final StringRedisTemplate redis;

    RedisMagicLinkStore(StringRedisTemplate redis) {
        this.redis = redis;
    }

    @Override
    public void save(MagicLinkTokenHash hash, EmailAddress address, Duration validity) {
        redis.opsForValue().set(KEY_PREFIX + hash.value(), address.value(), validity);
    }
}
