package fr.ephemere.identity.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;

import fr.ephemere.TestcontainersConfiguration;
import fr.ephemere.identity.application.port.SolvedChallengeRegistry;
import fr.ephemere.identity.domain.SolvedChallenge;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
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
class RedisSolvedChallengeRegistryTests {

    private static final Duration TIME_TO_LIVE = Duration.ofMinutes(12);

    private final SolvedChallengeRegistry registry;
    private final StringRedisTemplate redis;

    @Autowired
    RedisSolvedChallengeRegistryTests(SolvedChallengeRegistry registry, StringRedisTemplate redis) {
        this.registry = registry;
        this.redis = redis;
    }

    @Test
    void should_accept_a_challenge_the_first_time_only() {
        SolvedChallenge challenge = uniqueChallenge();

        assertThat(registry.markUsed(challenge, TIME_TO_LIVE)).isTrue();
        assertThat(registry.markUsed(challenge, TIME_TO_LIVE)).isFalse();
    }

    @Test
    void should_remember_a_challenge_until_it_expires_and_no_longer() {
        SolvedChallenge challenge = uniqueChallenge();

        registry.markUsed(challenge, TIME_TO_LIVE);

        // getExpire returns -1 for a key without expiry and -2 for a missing key: both fail here.
        assertThat(redis.getExpire("identity:anti-bot:solved:" + challenge.signature(), TimeUnit.SECONDS))
                .isBetween(1L, TIME_TO_LIVE.toSeconds());
    }

    @Test
    void should_accept_a_challenge_only_once_under_simultaneous_requests() throws Exception {
        SolvedChallenge challenge = uniqueChallenge();
        List<Callable<Boolean>> attempts = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            attempts.add(() -> registry.markUsed(challenge, TIME_TO_LIVE));
        }

        List<Boolean> accepted = new ArrayList<>();
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (Future<Boolean> attempt : executor.invokeAll(attempts)) {
                accepted.add(attempt.get());
            }
        }

        assertThat(accepted).filteredOn(Boolean::booleanValue).hasSize(1);
    }

    private static SolvedChallenge uniqueChallenge() {
        return new SolvedChallenge(UUID.randomUUID().toString().replace("-", ""), Instant.now().plus(TIME_TO_LIVE));
    }
}
