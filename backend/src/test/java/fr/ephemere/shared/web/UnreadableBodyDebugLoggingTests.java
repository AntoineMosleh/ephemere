package fr.ephemere.shared.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fr.ephemere.TestcontainersConfiguration;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Turning on DEBUG everywhere, to investigate an incident, must not log a value sent by a person:
 * Spring's web layer would otherwise log the parser's message, which quotes it (review of #99).
 */
@Import(TestcontainersConfiguration.class)
@SpringBootTest(properties = "logging.level.root=DEBUG")
@AutoConfigureMockMvc
@ExtendWith(OutputCaptureExtension.class)
class UnreadableBodyDebugLoggingTests {

    private final MockMvc mockMvc;

    @Autowired
    UnreadableBodyDebugLoggingTests(MockMvc mockMvc) {
        this.mockMvc = mockMvc;
    }

    @Test
    void should_not_log_the_value_of_an_unreadable_body_even_in_debug(CapturedOutput output) throws Exception {
        String secret = "SECRET_" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        mockMvc.perform(post("/api/session").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"token\":" + secret + "}"))
                .andExpect(status().isBadRequest());

        assertThat(output.getAll()).doesNotContain(secret);
    }
}
