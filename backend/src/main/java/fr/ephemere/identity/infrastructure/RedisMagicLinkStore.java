package fr.ephemere.identity.infrastructure;

import fr.ephemere.identity.application.port.MagicLinkStore;
import fr.ephemere.identity.domain.EmailAddress;
import fr.ephemere.identity.domain.MagicLinkTokenHash;
import fr.ephemere.identity.domain.PendingMagicLink;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

/**
 * Pending magic links in Redis (ADR 0003), as JSON. Redis drops each one when its time to live ends.
 * GETDEL reads and deletes in one atomic command: a link can be taken only once, even by simultaneous requests.
 */
@Component
class RedisMagicLinkStore implements MagicLinkStore {

    private static final String KEY_PREFIX = "identity:magic-link:";

    private final StringRedisTemplate redis;
    private final JsonMapper json;

    RedisMagicLinkStore(StringRedisTemplate redis, JsonMapper json) {
        this.redis = redis;
        this.json = json;
    }

    @Override
    public void save(MagicLinkTokenHash hash, PendingMagicLink link, Duration timeToLive) {
        StoredLink stored = new StoredLink(link.address().value(), link.expiresAt());
        redis.opsForValue().set(key(hash), json.writeValueAsString(stored), timeToLive);
    }

    @Override
    public Optional<PendingMagicLink> take(MagicLinkTokenHash hash) {
        return Optional.ofNullable(redis.opsForValue().getAndDelete(key(hash)))
                .map(value -> json.readValue(value, StoredLink.class))
                .map(stored -> new PendingMagicLink(new EmailAddress(stored.address()), stored.expiresAt()));
    }

    private static String key(MagicLinkTokenHash hash) {
        return KEY_PREFIX + hash.value();
    }

    /** Storage format, kept apart from the domain model (ADR 0016). */
    private record StoredLink(String address, Instant expiresAt) {
    }
}
