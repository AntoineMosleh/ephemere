package fr.ephemere;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.DynamicPropertyRegistrar;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;
import org.testcontainers.utility.MountableFile;

/**
 * Real PostgreSQL, Redis and Mailpit for integration tests, configured like compose.yaml:
 * same images, same account script and same redis.conf. Started once and shared by every test context.
 * Passwords are test-only values.
 */
@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

    public static final String POSTGRES_IMAGE =
            "postgres:19.0-trixie@sha256:4ea94de574c17f0372722806c949757050fbb1cd7648410fe45d6bba275cc00e";
    public static final String REDIS_IMAGE =
            "redis:8.8.5-alpine3.23@sha256:32fb980644407920ae4a8879ae4a92146b118f8efe9f512647f6700bfca01ca4";

    public static final String MAILPIT_IMAGE =
            "axllent/mailpit:v1.34.1@sha256:1c0beb8db617aa61841cfcbb166529a6c246f606059038e3b0bf08d609fbfb3d";

    public static final String MIGRATION_PASSWORD = "test-only-migration-password";
    public static final String APP_PASSWORD = "test-only-app-password";
    public static final String REDIS_PASSWORD = "test-only-redis-password";
    public static final String ANTI_BOT_CHALLENGE_SECRET = "test-only-anti-bot-challenge-secret-0123456789";
    public static final String RATE_LIMIT_KEY_SECRET = "test-only-rate-limit-key-secret-0123456789";
    /** Test-only Redis user, limited to reading the configuration; it does not exist in compose.yaml. */
    public static final String REDIS_PROBE_USER = "probe";
    public static final String REDIS_PROBE_PASSWORD = "test-only-probe-password";

    private static final int REDIS_PORT = 6379;
    private static final int MAILPIT_SMTP_PORT = 1025;
    private static final int MAILPIT_API_PORT = 8025;

    public static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer(
            DockerImageName.parse(POSTGRES_IMAGE).asCompatibleSubstituteFor("postgres"))
            .withEnv("EPHEMERE_MIGRATION_PASSWORD", MIGRATION_PASSWORD)
            .withEnv("EPHEMERE_APP_PASSWORD", APP_PASSWORD)
            .withCopyFileToContainer(
                    MountableFile.forHostPath("../docker/postgres/init/01-create-roles.sh", 0755),
                    "/docker-entrypoint-initdb.d/01-create-roles.sh");

    @SuppressWarnings("resource")
    public static final GenericContainer<?> REDIS = new GenericContainer<>(DockerImageName.parse(REDIS_IMAGE))
            .withCopyFileToContainer(
                    MountableFile.forHostPath("../docker/redis/redis.conf", 0644),
                    "/usr/local/etc/redis/redis.conf")
            .withCommand("redis-server", "/usr/local/etc/redis/redis.conf",
                    "--user", "ephemere", "on", ">" + REDIS_PASSWORD,
                    "~*", "&*", "+@all", "-@dangerous", "+info",
                    "--user", REDIS_PROBE_USER, "on", ">" + REDIS_PROBE_PASSWORD, "+config|get")
            .withExposedPorts(REDIS_PORT)
            .waitingFor(Wait.forLogMessage(".*Ready to accept connections.*", 1));

    /** No relay is configured, as in compose.yaml: captured e-mails never leave the container. */
    @SuppressWarnings("resource")
    public static final GenericContainer<?> MAILPIT = new GenericContainer<>(DockerImageName.parse(MAILPIT_IMAGE))
            .withExposedPorts(MAILPIT_SMTP_PORT, MAILPIT_API_PORT)
            .waitingFor(Wait.forHttp("/readyz").forPort(MAILPIT_API_PORT));

    static {
        POSTGRES.start();
        REDIS.start();
        MAILPIT.start();
    }

    public static String postgresUrl() {
        return "jdbc:postgresql://" + POSTGRES.getHost() + ":" + POSTGRES.getMappedPort(5432)
                + "/ephemere?currentSchema=ephemere";
    }

    public static int redisPort() {
        return REDIS.getMappedPort(REDIS_PORT);
    }

    public static String mailpitApiUrl() {
        return "http://" + MAILPIT.getHost() + ":" + MAILPIT.getMappedPort(MAILPIT_API_PORT);
    }

    @Bean
    DynamicPropertyRegistrar containerProperties() {
        return registry -> {
            registry.add("spring.datasource.url", TestcontainersConfiguration::postgresUrl);
            registry.add("EPHEMERE_APP_PASSWORD", () -> APP_PASSWORD);
            registry.add("EPHEMERE_MIGRATION_PASSWORD", () -> MIGRATION_PASSWORD);
            registry.add("spring.data.redis.host", REDIS::getHost);
            registry.add("spring.data.redis.port", TestcontainersConfiguration::redisPort);
            registry.add("REDIS_PASSWORD", () -> REDIS_PASSWORD);
            registry.add("EPHEMERE_ANTIBOT_CHALLENGESECRET", () -> ANTI_BOT_CHALLENGE_SECRET);
            registry.add("EPHEMERE_RATELIMIT_KEYSECRET", () -> RATE_LIMIT_KEY_SECRET);
            registry.add("spring.mail.host", MAILPIT::getHost);
            registry.add("spring.mail.port", () -> MAILPIT.getMappedPort(MAILPIT_SMTP_PORT));
        };
    }
}
