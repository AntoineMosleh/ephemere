package fr.ephemere.shared.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fr.ephemere.Mailpit;
import fr.ephemere.TestcontainersConfiguration;
import java.util.UUID;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.logging.LogLevel;
import org.springframework.boot.logging.LoggingSystem;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Turning on DEBUG everywhere, to investigate an incident, must not log a value sent by a person:
 * Spring's web layer would log the parser's message, which quotes it, and the mail library the whole
 * SMTP exchange, magic link included (review of #99).
 */
@Import(TestcontainersConfiguration.class)
@SpringBootTest(properties = "logging.level.root=DEBUG")
@AutoConfigureMockMvc
@ExtendWith(OutputCaptureExtension.class)
class UnreadableBodyDebugLoggingTests {

    private static final String ANTI_BOT_PROOF = "dW52ZXJpZmllZA==";

    private final MockMvc mockMvc;

    @Autowired
    UnreadableBodyDebugLoggingTests(MockMvc mockMvc) {
        this.mockMvc = mockMvc;
    }

    /** The logging system outlives this test's context: put the root level back for the test classes run after it. */
    @AfterAll
    static void restoreRootLevel() {
        LoggingSystem.get(UnreadableBodyDebugLoggingTests.class.getClassLoader())
                .setLogLevel(LoggingSystem.ROOT_LOGGER_NAME, LogLevel.INFO);
    }

    @Test
    void should_not_log_the_value_of_an_unreadable_body_even_in_debug(CapturedOutput output) throws Exception {
        String secret = "SECRET_" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        mockMvc.perform(post("/api/session").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"token\":" + secret + "}"))
                .andExpect(status().isBadRequest());

        assertThat(output.getAll()).doesNotContain(secret);
    }

    @Test
    void should_not_log_the_address_nor_the_link_of_a_magic_link_even_in_debug(CapturedOutput output) throws Exception {
        String address = "debug-" + UUID.randomUUID() + "@example.org";

        mockMvc.perform(post("/api/magic-links").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + address + "\",\"antiBotProof\":\"" + ANTI_BOT_PROOF + "\"}"))
                .andExpect(status().isAccepted());

        assertThat(Mailpit.textReceivedBy(address)).contains("#token=");
        assertThat(output.getAll()).doesNotContain(address, "#token=");
    }
}
