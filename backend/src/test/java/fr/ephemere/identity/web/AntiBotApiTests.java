package fr.ephemere.identity.web;

import static com.atlassian.oai.validator.mockmvc.OpenApiValidationMatchers.openApi;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.matchesRegex;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.atlassian.oai.validator.OpenApiInteractionValidator;
import com.atlassian.oai.validator.report.LevelResolver;
import com.atlassian.oai.validator.report.ValidationReport;
import fr.ephemere.TestcontainersConfiguration;
import fr.ephemere.identity.AntiBotProofs;
import fr.ephemere.identity.AntiBotSolver;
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
import org.springframework.test.web.servlet.ResultActions;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
@ExtendWith(OutputCaptureExtension.class)
class AntiBotApiTests {

    private static final String CONTRACT = "../contracts/openapi.yaml";
    /** For requests that break the contract on purpose: only the response is checked against it. */
    private static final OpenApiInteractionValidator RESPONSE_CONTRACT = OpenApiInteractionValidator
            .createForSpecificationUrl(CONTRACT)
            .withLevelResolver(LevelResolver.create().withLevel("validation.request", ValidationReport.Level.IGNORE).build())
            .build();

    private final MockMvc mockMvc;

    @Autowired
    AntiBotApiTests(MockMvc mockMvc) {
        this.mockMvc = mockMvc;
    }

    @Test
    void should_issue_a_signed_challenge_that_is_never_cached() throws Exception {
        challengeFrom(AntiBotProofs.randomTestAddress())
                .andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", "no-store"))
                .andExpect(jsonPath("$.challenge.signature").isString())
                .andExpect(jsonPath("$.expiresAt").isString())
                .andExpect(openApi().isValid(CONTRACT));
    }

    @Test
    void should_refuse_a_31st_challenge_within_a_minute_from_the_same_client_and_say_when_to_retry() throws Exception {
        String client = AntiBotProofs.randomTestAddress();
        for (int i = 0; i < 30; i++) {
            challengeFrom(client).andExpect(status().isOk());
        }

        challengeFrom(client)
                .andExpect(status().isTooManyRequests())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("RATE_LIMITED"))
                .andExpect(header().string("Retry-After", matchesRegex("[1-9][0-9]*")))
                .andExpect(openApi().isValid(CONTRACT));
        challengeFrom(AntiBotProofs.randomTestAddress()).andExpect(status().isOk());
    }

    @Test
    void should_refuse_a_registration_without_proof_with_403_and_never_400() throws Exception {
        requestMagicLink("{\"email\":\"" + uniqueAddress() + "\"}")
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("ANTI_BOT_CHALLENGE_FAILED"))
                .andExpect(openApi().isValid(RESPONSE_CONTRACT));
    }

    @Test
    void should_check_the_proof_before_anything_else_in_the_request() throws Exception {
        requestMagicLink("{}")
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("ANTI_BOT_CHALLENGE_FAILED"));
    }

    @Test
    void should_refuse_a_malformed_or_too_long_proof_with_403() throws Exception {
        requestMagicLink(body(uniqueAddress(), "not base64!"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("ANTI_BOT_CHALLENGE_FAILED"))
                .andExpect(openApi().isValid(RESPONSE_CONTRACT));
        requestMagicLink(body(uniqueAddress(), "A".repeat(4097)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("ANTI_BOT_CHALLENGE_FAILED"));
    }

    @Test
    void should_refuse_a_wrong_solution_with_403() throws Exception {
        String wrong = AntiBotSolver.wrongSolution(AntiBotProofs.challenge(mockMvc));

        requestMagicLink(body(uniqueAddress(), wrong))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("ANTI_BOT_CHALLENGE_FAILED"))
                .andExpect(openApi().isValid(CONTRACT));
    }

    @Test
    void should_accept_a_solved_challenge_once_and_refuse_it_the_second_time() throws Exception {
        String proof = AntiBotProofs.solved(mockMvc);

        requestMagicLink(body(uniqueAddress(), proof)).andExpect(status().isAccepted());
        requestMagicLink(body(uniqueAddress(), proof))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("ANTI_BOT_CHALLENGE_FAILED"))
                .andExpect(openApi().isValid(CONTRACT));
    }

    @Test
    void should_answer_exactly_the_same_way_whatever_the_reason_of_the_refusal() throws Exception {
        String proof = AntiBotProofs.solved(mockMvc);
        requestMagicLink(body(uniqueAddress(), proof)).andExpect(status().isAccepted());

        String missing = refusalBody("{\"email\":\"" + uniqueAddress() + "\"}");
        String malformed = refusalBody(body(uniqueAddress(), "not base64!"));
        String wrong = refusalBody(body(uniqueAddress(), AntiBotSolver.wrongSolution(AntiBotProofs.challenge(mockMvc))));
        String reused = refusalBody(body(uniqueAddress(), proof));

        assertThat(malformed).isEqualTo(missing);
        assertThat(wrong).isEqualTo(missing);
        assertThat(reused).isEqualTo(missing);
    }

    @Test
    void should_never_log_a_challenge_or_a_proof(CapturedOutput output) throws Exception {
        String proof = AntiBotProofs.solved(mockMvc);

        requestMagicLink(body(uniqueAddress(), proof));
        requestMagicLink(body(uniqueAddress(), proof));

        assertThat(output.getAll()).doesNotContain(proof);
    }

    private ResultActions challengeFrom(String client) throws Exception {
        return mockMvc.perform(get("/api/anti-bot-challenge").with(request -> {
            request.setRemoteAddr(client);
            return request;
        }));
    }

    private ResultActions requestMagicLink(String body) throws Exception {
        return mockMvc.perform(post("/api/magic-links").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private String refusalBody(String body) throws Exception {
        return requestMagicLink(body).andExpect(status().isForbidden()).andReturn().getResponse().getContentAsString();
    }

    private static String body(String address, String proof) {
        return "{\"email\":\"" + address + "\",\"antiBotProof\":\"" + proof + "\"}";
    }

    private static String uniqueAddress() {
        return "anti-bot-" + UUID.randomUUID() + "@example.org";
    }
}
