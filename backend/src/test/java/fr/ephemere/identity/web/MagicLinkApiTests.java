package fr.ephemere.identity.web;

import static com.atlassian.oai.validator.mockmvc.OpenApiValidationMatchers.openApi;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.matchesRegex;
import static org.hamcrest.Matchers.not;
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
import fr.ephemere.identity.domain.MagicLinkToken;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
@ExtendWith(OutputCaptureExtension.class)
class MagicLinkApiTests {

    private static final String CONTRACT = "../contracts/openapi.yaml";
    /** For requests that break the contract on purpose: only the response is checked against it. */
    private static final OpenApiInteractionValidator RESPONSE_CONTRACT = OpenApiInteractionValidator
            .createForSpecificationUrl(CONTRACT)
            .withLevelResolver(LevelResolver.create().withLevel("validation.request", ValidationReport.Level.IGNORE).build())
            .build();
    private static final JsonMapper JSON = JsonMapper.builder().build();
    private static final Pattern TOKEN_IN_LINK = Pattern.compile("/connexion#token=([A-Za-z0-9_-]+)");

    private final MockMvc mockMvc;
    private final StringRedisTemplate redis;

    @Autowired
    MagicLinkApiTests(MockMvc mockMvc, StringRedisTemplate redis) {
        this.mockMvc = mockMvc;
        this.redis = redis;
    }

    @Test
    void should_accept_the_request_as_described_by_the_contract() throws Exception {
        requestMagicLink("{\"email\":\"" + uniqueAddress() + "\"}")
                .andExpect(status().isAccepted())
                .andExpect(openApi().isValid(CONTRACT));
    }

    @Test
    void should_send_a_link_whose_token_opens_the_pending_sign_in() throws Exception {
        String address = uniqueAddress();

        requestMagicLink("{\"email\":\"" + address + "\"}");

        MagicLinkToken token = tokenReceivedBy(address);
        assertThat(redis.opsForValue().get("identity:magic-link:" + token.hash().value())).isEqualTo(address);
    }

    @Test
    void should_answer_the_same_way_for_any_address_so_that_accounts_cannot_be_enumerated() throws Exception {
        String first = requestMagicLink("{\"email\":\"" + uniqueAddress() + "\"}")
                .andReturn().getResponse().getContentAsString();
        String second = requestMagicLink("{\"email\":\"" + uniqueAddress() + "\"}")
                .andReturn().getResponse().getContentAsString();

        assertThat(first).isEmpty();
        assertThat(second).isEqualTo(first);
    }

    @Test
    void should_refuse_a_malformed_address_without_echoing_it() throws Exception {
        requestMagicLink("{\"email\":\"not-an-address\"}")
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.violations[0].field").value("email"))
                .andExpect(jsonPath("$.violations[0].code").value("INVALID_FORMAT"))
                .andExpect(content().string(not(containsString("not-an-address"))))
                .andExpect(openApi().isValid(RESPONSE_CONTRACT));
    }

    @Test
    void should_refuse_a_missing_address() throws Exception {
        requestMagicLink("{}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.violations[0].code").value("REQUIRED"));
    }

    @Test
    void should_refuse_an_address_that_is_too_long() throws Exception {
        requestMagicLink("{\"email\":\"" + "a".repeat(243) + "@example.org\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.violations[0].code").value("TOO_LONG"));
    }

    @Test
    void should_refuse_a_fourth_request_within_15_minutes_and_say_when_to_retry() throws Exception {
        String body = "{\"email\":\"" + uniqueAddress() + "\"}";
        for (int i = 0; i < 3; i++) {
            requestMagicLink(body).andExpect(status().isAccepted());
        }

        requestMagicLink(body)
                .andExpect(status().isTooManyRequests())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("RATE_LIMITED"))
                .andExpect(header().string("Retry-After", matchesRegex("[1-9][0-9]*")))
                .andExpect(openApi().isValid(CONTRACT));
    }

    @Test
    void should_never_log_the_link_the_token_or_the_address(CapturedOutput output) throws Exception {
        String address = uniqueAddress();

        requestMagicLink("{\"email\":\"" + address + "\"}");

        MagicLinkToken token = tokenReceivedBy(address);
        assertThat(output.getAll()).doesNotContain(token.value(), "#token=", address);
    }

    @Test
    void should_answer_not_implemented_for_identity_operations_of_later_tickets() throws Exception {
        mockMvc.perform(get("/api/session"))
                .andExpect(status().isNotImplemented())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
    }

    private ResultActions requestMagicLink(String body) throws Exception {
        return mockMvc.perform(post("/api/magic-links").contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private static String uniqueAddress() {
        return "api-" + UUID.randomUUID() + "@example.org";
    }

    private static MagicLinkToken tokenReceivedBy(String address) throws IOException, InterruptedException {
        JsonNode found = mailpit("/api/v1/search?query=to:" + address);
        assertThat(found.path("messages_count").asInt()).as("e-mails received by " + address).isEqualTo(1);
        String id = found.path("messages").path(0).path("ID").asString();
        Matcher link = TOKEN_IN_LINK.matcher(mailpit("/api/v1/message/" + id).path("Text").asString());
        assertThat(link.find()).as("a magic link in the e-mail").isTrue();
        return new MagicLinkToken(link.group(1));
    }

    private static JsonNode mailpit(String path) throws IOException, InterruptedException {
        try (HttpClient client = HttpClient.newHttpClient()) {
            HttpRequest request = HttpRequest.newBuilder(URI.create(TestcontainersConfiguration.mailpitApiUrl() + path))
                    .build();
            return JSON.readTree(client.send(request, HttpResponse.BodyHandlers.ofString()).body());
        }
    }
}
