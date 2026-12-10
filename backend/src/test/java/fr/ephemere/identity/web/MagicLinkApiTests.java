package fr.ephemere.identity.web;

import static com.atlassian.oai.validator.mockmvc.OpenApiValidationMatchers.openApi;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.matchesRegex;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.atlassian.oai.validator.OpenApiInteractionValidator;
import com.atlassian.oai.validator.report.LevelResolver;
import com.atlassian.oai.validator.report.ValidationReport;
import fr.ephemere.Mailpit;
import fr.ephemere.TestcontainersConfiguration;
import fr.ephemere.identity.application.UseMagicLink;
import fr.ephemere.identity.domain.EmailAddress;
import fr.ephemere.identity.domain.MagicLinkToken;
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
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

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
    private static final Pattern TOKEN_IN_LINK = Pattern.compile("/connexion#token=([A-Za-z0-9_-]+)");
    /**
     * The contract requires an anti-bot proof (ticket #86), which the server does not verify yet:
     * replace it with a solved challenge in the server-side verification ticket.
     */
    private static final String UNVERIFIED_ANTI_BOT_PROOF = "dW52ZXJpZmllZA==";

    private final MockMvc mockMvc;
    private final UseMagicLink useMagicLink;

    @Autowired
    MagicLinkApiTests(MockMvc mockMvc, UseMagicLink useMagicLink) {
        this.mockMvc = mockMvc;
        this.useMagicLink = useMagicLink;
    }

    @Test
    void should_accept_the_request_as_described_by_the_contract() throws Exception {
        requestMagicLink(bodyWithEmail(uniqueAddress()))
                .andExpect(status().isAccepted())
                .andExpect(openApi().isValid(CONTRACT));
    }

    @Test
    void should_send_a_link_whose_token_can_be_used_to_sign_in() throws Exception {
        String address = uniqueAddress();

        requestMagicLink(bodyWithEmail(address));

        assertThat(useMagicLink.use(tokenReceivedBy(address))).isEqualTo(new EmailAddress(address));
    }

    @Test
    void should_answer_the_same_way_for_any_address_so_that_accounts_cannot_be_enumerated() throws Exception {
        String first = requestMagicLink(bodyWithEmail(uniqueAddress()))
                .andReturn().getResponse().getContentAsString();
        String second = requestMagicLink(bodyWithEmail(uniqueAddress()))
                .andReturn().getResponse().getContentAsString();

        assertThat(first).isEmpty();
        assertThat(second).isEqualTo(first);
    }

    @Test
    void should_refuse_a_malformed_address_without_echoing_it() throws Exception {
        requestMagicLink(bodyWithEmail("not-an-address"))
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
        requestMagicLink("{\"antiBotProof\":\"" + UNVERIFIED_ANTI_BOT_PROOF + "\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.violations[0].code").value("REQUIRED"));
    }

    @Test
    void should_refuse_an_address_that_is_too_long() throws Exception {
        requestMagicLink(bodyWithEmail("a".repeat(243) + "@example.org"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.violations[0].code").value("TOO_LONG"));
    }

    @Test
    void should_refuse_a_fourth_request_within_15_minutes_and_say_when_to_retry() throws Exception {
        String body = bodyWithEmail(uniqueAddress());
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

        requestMagicLink(bodyWithEmail(address));

        MagicLinkToken token = tokenReceivedBy(address);
        assertThat(output.getAll()).doesNotContain(token.value(), "#token=", address);
    }

    @Test
    void should_answer_not_implemented_for_identity_operations_of_later_tickets() throws Exception {
        mockMvc.perform(get("/api/me/profile").with(user("someone")))
                .andExpect(status().isNotImplemented())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
    }

    private ResultActions requestMagicLink(String body) throws Exception {
        return mockMvc.perform(post("/api/magic-links").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private static String bodyWithEmail(String address) {
        return "{\"email\":\"" + address + "\",\"antiBotProof\":\"" + UNVERIFIED_ANTI_BOT_PROOF + "\"}";
    }

    private static String uniqueAddress() {
        return "api-" + UUID.randomUUID() + "@example.org";
    }

    private static MagicLinkToken tokenReceivedBy(String address) throws Exception {
        Matcher link = TOKEN_IN_LINK.matcher(Mailpit.textReceivedBy(address));
        assertThat(link.find()).as("a magic link in the e-mail").isTrue();
        return new MagicLinkToken(link.group(1));
    }
}
