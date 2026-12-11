package fr.ephemere.shared.web;

import static com.atlassian.oai.validator.mockmvc.OpenApiValidationMatchers.openApi;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fr.ephemere.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.info.BuildProperties;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class VersionApiTests {

    private static final String CONTRACT = "../contracts/openapi.yaml";

    private final MockMvc mockMvc;
    private final BuildProperties buildProperties;

    @Autowired
    VersionApiTests(MockMvc mockMvc, BuildProperties buildProperties) {
        this.mockMvc = mockMvc;
        this.buildProperties = buildProperties;
    }

    @Test
    void should_return_the_application_version_as_described_by_the_contract() throws Exception {
        mockMvc.perform(get("/api/version").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.version").value(buildProperties.getVersion()))
                .andExpect(openApi().isValid(CONTRACT));
    }

    @Test
    void should_answer_errors_with_problem_details_and_no_internal_detail() throws Exception {
        mockMvc.perform(post("/api/version").with(csrf()))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                // RFC 9457: an absent type means "about:blank", the contract's default; Spring omits it.
                .andExpect(jsonPath("$.type").doesNotExist())
                .andExpect(jsonPath("$.status").value(405))
                .andExpect(jsonPath("$.title").exists())
                .andExpect(jsonPath("$.trace").doesNotExist())
                .andExpect(jsonPath("$.exception").doesNotExist())
                .andExpect(jsonPath("$.message").doesNotExist())
                .andExpect(jsonPath("$.path").doesNotExist())
                .andExpect(jsonPath("$.timestamp").doesNotExist());
    }
}
