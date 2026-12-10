package fr.ephemere.identity.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;

import fr.ephemere.TestcontainersConfiguration;
import fr.ephemere.identity.application.port.MagicLinkStore;
import fr.ephemere.identity.domain.EmailAddress;
import fr.ephemere.identity.domain.MagicLinkTokenHash;
import fr.ephemere.identity.domain.PendingMagicLink;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.redis.core.StringRedisTemplate;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class RedisMagicLinkStoreTests {

    private static final PendingMagicLink LINK =
            new PendingMagicLink(new EmailAddress("personne@example.org"), Instant.parse("2026-12-10T20:15:00Z"));
    private static final Duration TIME_TO_LIVE = Duration.ofMinutes(15);

    private final MagicLinkStore store;
    private final StringRedisTemplate redis;

    @Autowired
    RedisMagicLinkStoreTests(MagicLinkStore store, StringRedisTemplate redis) {
        this.store = store;
        this.redis = redis;
    }

    @Test
    void should_give_back_the_pending_link_saved_under_the_token_hash() {
        MagicLinkTokenHash hash = uniqueHash();
        store.save(hash, LINK, TIME_TO_LIVE);

        assertThat(store.take(hash)).contains(LINK);
    }

    @Test
    void should_give_back_a_pending_link_only_once() {
        MagicLinkTokenHash hash = uniqueHash();
        store.save(hash, LINK, TIME_TO_LIVE);
        store.take(hash);

        assertThat(store.take(hash)).isEmpty();
    }

    @Test
    void should_find_nothing_under_an_unknown_hash() {
        assertThat(store.take(uniqueHash())).isEmpty();
    }

    @Test
    void should_let_redis_drop_the_link_after_its_time_to_live() {
        MagicLinkTokenHash hash = uniqueHash();

        store.save(hash, LINK, TIME_TO_LIVE);

        assertThat(redis.getExpire("identity:magic-link:" + hash.value(), TimeUnit.SECONDS)).isBetween(1L, 900L);
    }

    @Test
    void should_give_back_a_link_to_a_single_caller_under_simultaneous_uses() throws Exception {
        MagicLinkTokenHash hash = uniqueHash();
        store.save(hash, LINK, TIME_TO_LIVE);
        List<Callable<Optional<PendingMagicLink>>> uses = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            uses.add(() -> store.take(hash));
        }

        List<Optional<PendingMagicLink>> results = new ArrayList<>();
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (Future<Optional<PendingMagicLink>> result : executor.invokeAll(uses)) {
                results.add(result.get());
            }
        }

        assertThat(results).filteredOn(Optional::isPresent).hasSize(1);
    }

    private static MagicLinkTokenHash uniqueHash() {
        return new MagicLinkTokenHash(UUID.randomUUID().toString());
    }
}
