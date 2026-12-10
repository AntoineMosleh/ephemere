package fr.ephemere.identity.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;

import fr.ephemere.TestcontainersConfiguration;
import fr.ephemere.identity.application.port.MagicLinkStore;
import fr.ephemere.identity.domain.EmailAddress;
import fr.ephemere.identity.domain.MagicLinkTokenHash;
import java.time.Duration;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.redis.core.StringRedisTemplate;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class RedisMagicLinkStoreTests {

    private static final MagicLinkTokenHash HASH = new MagicLinkTokenHash("0123456789abcdef");
    private static final String KEY = "identity:magic-link:0123456789abcdef";

    private final MagicLinkStore store;
    private final StringRedisTemplate redis;

    @Autowired
    RedisMagicLinkStoreTests(MagicLinkStore store, StringRedisTemplate redis) {
        this.store = store;
        this.redis = redis;
    }

    @Test
    void should_keep_the_address_under_the_token_hash() {
        store.save(HASH, new EmailAddress("personne@example.org"), Duration.ofMinutes(15));

        assertThat(redis.opsForValue().get(KEY)).isEqualTo("personne@example.org");
    }

    @Test
    void should_expire_the_link_after_its_validity() {
        store.save(HASH, new EmailAddress("personne@example.org"), Duration.ofMinutes(15));

        assertThat(redis.getExpire(KEY, TimeUnit.SECONDS)).isBetween(1L, 900L);
    }
}
