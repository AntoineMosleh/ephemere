package fr.ephemere.shared.web;

import static com.atlassian.oai.validator.mockmvc.OpenApiValidationMatchers.openApi;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.atlassian.oai.validator.OpenApiInteractionValidator;
import com.atlassian.oai.validator.report.LevelResolver;
import com.atlassian.oai.validator.report.ValidationReport;
import fr.ephemere.TestcontainersConfiguration;
import fr.ephemere.identity.application.port.MagicLinkStore;
import fr.ephemere.identity.domain.EmailAddress;
import fr.ephemere.identity.domain.MagicLinkPolicy;
import fr.ephemere.identity.domain.MagicLinkToken;
import fr.ephemere.identity.domain.PendingMagicLink;
import jakarta.servlet.http.Cookie;
import java.time.Clock;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** Unreadable request bodies on the real routes (ticket #99): 400 VALIDATION_FAILED, no value echoed or logged. */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
@ExtendWith(OutputCaptureExtension.class)
class UnreadableBodyApiTests {

    /** These requests break the contract on purpose: only the response is checked against it. */
    private static final OpenApiInteractionValidator RESPONSE_CONTRACT = OpenApiInteractionValidator
            .createForSpecificationUrl("../contracts/openapi.yaml")
            .withLevelResolver(LevelResolver.create().withLevel("validation.request", ValidationReport.Level.IGNORE).build())
            .build();

    private final MockMvc mockMvc;
    private final MagicLinkStore magicLinks;
    private final Clock clock;

    @Autowired
    UnreadableBodyApiTests(MockMvc mockMvc, MagicLinkStore magicLinks, Clock clock) {
        this.mockMvc = mockMvc;
        this.magicLinks = magicLinks;
        this.clock = clock;
    }

    @Test
    void should_refuse_broken_json_on_magic_links(CapturedOutput output) throws Exception {
        String secret = "broken-" + UUID.randomUUID();

        send(post("/api/magic-links"), "{\"email\":\"" + secret)
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(content().string(not(containsString(secret))))
                .andExpect(openApi().isValid(RESPONSE_CONTRACT));

        assertThat(output.getAll()).doesNotContain(secret);
    }

    @Test
    void should_refuse_broken_json_on_session() throws Exception {
        send(post("/api/session"), "{\"token\":")
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(openApi().isValid(RESPONSE_CONTRACT));
    }

    @Test
    void should_name_a_malformed_birth_date_without_echoing_or_logging_it(CapturedOutput output) throws Exception {
        String date = "12/04/1998";

        register(registration("\"" + date + "\"", "\"FEMALE\""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.violations[0].field").value("birthDate"))
                .andExpect(jsonPath("$.violations[0].code").value("INVALID_FORMAT"))
                .andExpect(content().string(not(containsString(date))))
                .andExpect(openApi().isValid(RESPONSE_CONTRACT));

        assertThat(output.getAll()).doesNotContain(date);
    }

    @Test
    void should_name_a_sex_out_of_the_list_without_echoing_or_logging_it(CapturedOutput output) throws Exception {
        String sex = "SECRET_" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        register(registration("\"1998-04-12\"", "\"" + sex + "\""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.violations[0].field").value("sex"))
                .andExpect(content().string(not(containsString(sex))))
                .andExpect(openApi().isValid(RESPONSE_CONTRACT));

        assertThat(output.getAll()).doesNotContain(sex);
    }

    private ResultActions register(String body) throws Exception {
        return send(post("/api/me/registration").cookie(openSession()), body);
    }

    private ResultActions send(org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder request,
            String body) throws Exception {
        return mockMvc.perform(request.with(csrf()).contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private static String registration(String birthDate, String sex) {
        return "{\"birthDate\":" + birthDate + ",\"adultCertified\":true,\"termsAccepted\":true,\"sex\":" + sex
                + ",\"showSexToInterlocutor\":false}";
    }

    private Cookie openSession() throws Exception {
        MagicLinkToken token = MagicLinkToken.generate();
        EmailAddress email = new EmailAddress("unreadable-" + UUID.randomUUID() + "@example.org");
        magicLinks.save(token.hash(), PendingMagicLink.issue(email, clock.instant()), MagicLinkPolicy.VALIDITY);
        String setCookie = send(post("/api/session"), "{\"token\":\"" + token.value() + "\"}")
                .andExpect(status().isOk())
                .andReturn().getResponse().getHeaders(HttpHeaders.SET_COOKIE).stream()
                .filter(cookie -> cookie.startsWith("__Host-SESSION="))
                .findFirst().orElseThrow();
        return new Cookie("__Host-SESSION", setCookie.substring(setCookie.indexOf('=') + 1, setCookie.indexOf(';')));
    }
}
