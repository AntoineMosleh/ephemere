package fr.ephemere;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.logging.LogLevel;
import org.springframework.boot.logging.LoggingSystem;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.core.env.Environment;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@ExtendWith(OutputCaptureExtension.class)
class LoggingConfigurationTests {

    private static final String PROBE = "structured logging probe";

    private final Environment environment;
    private final LoggingSystem loggingSystem;

    @Autowired
    LoggingConfigurationTests(Environment environment, LoggingSystem loggingSystem) {
        this.environment = environment;
        this.loggingSystem = loggingSystem;
    }

    @Test
    void should_write_console_logs_as_ecs_json(CapturedOutput output) {
        LoggerFactory.getLogger(LoggingConfigurationTests.class).info(PROBE);

        String probeLine = output.getOut().lines()
                .filter(line -> line.contains(PROBE))
                .findFirst()
                .orElseThrow();
        assertThat(probeLine).startsWith("{");
        JsonNode json = new ObjectMapper().readTree(probeLine);
        assertThat(json.path("message").asString()).isEqualTo(PROBE);
        assertThat(json.path("ecs").path("version").isMissingNode()).isFalse();
    }

    @Test
    void should_never_log_http_request_details() {
        assertThat(environment.getProperty("spring.mvc.log-request-details", Boolean.class)).isFalse();
    }

    @Test
    void should_keep_spring_web_logs_above_debug() {
        assertThat(loggingSystem.getLoggerConfiguration("org.springframework.web").getEffectiveLevel())
                .isNotIn(LogLevel.TRACE, LogLevel.DEBUG);
    }
}
