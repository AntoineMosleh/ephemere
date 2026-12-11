package fr.ephemere.identity.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;

import fr.ephemere.TestcontainersConfiguration;
import fr.ephemere.identity.application.port.RateLimiter;
import fr.ephemere.identity.application.port.RateLimiter.RateLimitDecision;
import java.time.Duration;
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
class RedisRateLimiterTests {

    private static final int MAX_REQUESTS = 3;
    private static final Duration WINDOW = Duration.ofMinutes(15);

    private final RateLimiter rateLimiter;
    private final StringRedisTemplate redis;

    @Autowired
    RedisRateLimiterTests(RateLimiter rateLimiter, StringRedisTemplate redis) {
        this.rateLimiter = rateLimiter;
        this.redis = redis;
    }

    @Test
    void should_allow_requests_up_to_the_limit() {
        String key = uniqueKey();

        for (int i = 0; i < MAX_REQUESTS; i++) {
            assertThat(rateLimiter.tryAcquire(key, MAX_REQUESTS, WINDOW)).isInstanceOf(RateLimitDecision.Allowed.class);
        }
    }

    @Test
    void should_refuse_the_request_over_the_limit_until_the_window_ends() {
        String key = uniqueKey();
        for (int i = 0; i < MAX_REQUESTS; i++) {
            rateLimiter.tryAcquire(key, MAX_REQUESTS, WINDOW);
        }

        RateLimitDecision decision = rateLimiter.tryAcquire(key, MAX_REQUESTS, WINDOW);

        assertThat(decision).isInstanceOfSatisfying(RateLimitDecision.Refused.class,
                refused -> assertThat(refused.retryAfter()).isBetween(Duration.ofSeconds(1), WINDOW));
    }

    @Test
    void should_count_each_key_separately() {
        String key = uniqueKey();
        for (int i = 0; i < MAX_REQUESTS; i++) {
            rateLimiter.tryAcquire(key, MAX_REQUESTS, WINDOW);
        }

        assertThat(rateLimiter.tryAcquire(uniqueKey(), MAX_REQUESTS, WINDOW))
                .isInstanceOf(RateLimitDecision.Allowed.class);
    }

    @Test
    void should_allow_again_once_the_window_is_over() throws InterruptedException {
        String key = uniqueKey();
        Duration shortWindow = Duration.ofMillis(500);
        rateLimiter.tryAcquire(key, 1, shortWindow);

        Thread.sleep(shortWindow.plusMillis(300));

        assertThat(rateLimiter.tryAcquire(key, 1, shortWindow)).isInstanceOf(RateLimitDecision.Allowed.class);
    }

    @Test
    void should_count_under_a_keyed_hash_of_the_key_with_an_expiry_so_that_no_address_is_kept_in_clear() {
        rateLimiter.tryAcquire("magic-link:personne@example.org", MAX_REQUESTS, WINDOW);

        // HMAC-SHA-256 of "magic-link:personne@example.org" with the test key secret, computed outside the code
        // under test (openssl dgst -sha256 -hmac). A plain hash of an IP address or a known e-mail address could be
        // reversed by trying every value; without the secret it cannot.
        // getExpire returns -1 for a key without expiry and -2 for a missing key: both fail here.
        assertThat(redis.getExpire(
                "identity:rate-limit:4b04d0a7c50f6520705e72e9ed889375233d89a8200beafbf69e666f454c6d29", TimeUnit.SECONDS))
                .isBetween(1L, 900L);
        assertThat(redis.hasKey("identity:rate-limit:magic-link:personne@example.org")).isFalse();
    }

    @Test
    void should_never_allow_more_than_the_limit_under_simultaneous_requests() throws Exception {
        String key = uniqueKey();
        List<Callable<RateLimitDecision>> requests = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            requests.add(() -> rateLimiter.tryAcquire(key, MAX_REQUESTS, WINDOW));
        }

        List<RateLimitDecision> decisions = new ArrayList<>();
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (Future<RateLimitDecision> decision : executor.invokeAll(requests)) {
                decisions.add(decision.get());
            }
        }

        assertThat(decisions).filteredOn(RateLimitDecision.Allowed.class::isInstance).hasSize(MAX_REQUESTS);
    }

    private static String uniqueKey() {
        return "test:" + UUID.randomUUID();
    }
}
