package fr.ephemere;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.lettuce.core.RedisClient;
import io.lettuce.core.RedisCommandExecutionException;
import io.lettuce.core.RedisConnectionException;
import io.lettuce.core.RedisURI;
import io.lettuce.core.api.StatefulRedisConnection;
import java.time.Duration;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class RedisIntegrationTests {

    private final StringRedisTemplate redis;

    @Autowired
    RedisIntegrationTests(StringRedisTemplate redis) {
        this.redis = redis;
    }

    @Test
    void should_read_and_write_with_the_application_account() {
        redis.opsForValue().set("test:probe", "value", Duration.ofSeconds(30));

        assertThat(redis.opsForValue().get("test:probe")).isEqualTo("value");
    }

    @Test
    void should_never_write_anything_on_disk() {
        RedisURI probe = uri().withAuthentication(
                TestcontainersConfiguration.REDIS_PROBE_USER, TestcontainersConfiguration.REDIS_PROBE_PASSWORD)
                .build();
        RedisClient client = RedisClient.create(probe);
        try (StatefulRedisConnection<String, String> connection = client.connect()) {
            Map<String, String> config = connection.sync().configGet("save", "appendonly");

            assertThat(config).containsEntry("save", "").containsEntry("appendonly", "no");
        } finally {
            client.shutdown();
        }
    }

    @Test
    void should_refuse_anonymous_connections() {
        assertConnectionRefused(uri().build(), "NOAUTH");
    }

    @Test
    void should_refuse_the_default_user() {
        assertConnectionRefused(uri().withAuthentication("default", "any-password").build(), "WRONGPASS");
    }

    @Test
    void should_deny_dangerous_commands_to_the_application_account() {
        assertThatThrownBy(() -> redis.execute(connection -> {
            connection.serverCommands().flushAll();
            return null;
        }, true))
                .isInstanceOf(DataAccessException.class)
                .rootCause()
                .hasMessageContaining("NOPERM");
    }

    /** Lettuce authenticates while connecting (HELLO): a refused user fails at connection time. */
    private static void assertConnectionRefused(RedisURI uri, String expectedError) {
        RedisClient client = RedisClient.create(uri);
        try {
            assertThatThrownBy(client::connect)
                    .isInstanceOf(RedisConnectionException.class)
                    .rootCause()
                    .isInstanceOf(RedisCommandExecutionException.class)
                    .hasMessageContaining(expectedError);
        } finally {
            client.shutdown();
        }
    }

    private static RedisURI.Builder uri() {
        return RedisURI.builder()
                .withHost(TestcontainersConfiguration.REDIS.getHost())
                .withPort(TestcontainersConfiguration.redisPort());
    }
}
