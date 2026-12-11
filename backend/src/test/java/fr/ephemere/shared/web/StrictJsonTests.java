package fr.ephemere.shared.web;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fr.ephemere.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/**
 * The contract forbids unknown fields everywhere (additionalProperties: false): a field the server
 * would silently ignore is refused instead, on every route (ticket #55).
 */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class StrictJsonTests {

    private final MockMvc mockMvc;

    @Autowired
    StrictJsonTests(MockMvc mockMvc) {
        this.mockMvc = mockMvc;
    }

    @Test
    void should_refuse_an_unknown_field_naming_it_without_its_value() throws Exception {
        mockMvc.perform(post("/api/session").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"token\":\"" + "a".repeat(43) + "\",\"role\":\"secret-admin-value\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.violations[0].field").value("role"))
                .andExpect(jsonPath("$.violations[0].code").value("INVALID_FORMAT"))
                .andExpect(content().string(not(containsString("secret-admin-value"))));
    }
}
