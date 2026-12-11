package fr.ephemere.identity.web;

import static com.atlassian.oai.validator.mockmvc.OpenApiValidationMatchers.openApi;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/** First sign-in through the API (SPEC §4.1, P7, P15, ticket #54). */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class RegistrationApiTests {

    private static final String CONTRACT = "../contracts/openapi.yaml";
    /** For requests that break the contract on purpose: only the response is checked against it. */
    private static final OpenApiInteractionValidator RESPONSE_CONTRACT = OpenApiInteractionValidator
            .createForSpecificationUrl(CONTRACT)
            .withLevelResolver(LevelResolver.create().withLevel("validation.request", ValidationReport.Level.IGNORE).build())
            .build();
    private static final ZoneId PARIS = ZoneId.of("Europe/Paris");

    private final MockMvc mockMvc;
    private final MagicLinkStore magicLinks;
    private final Clock clock;

    @Autowired
    RegistrationApiTests(MockMvc mockMvc, MagicLinkStore magicLinks, Clock clock) {
        this.mockMvc = mockMvc;
        this.magicLinks = magicLinks;
        this.clock = clock;
    }

    @Test
    void should_register_the_signed_in_person_as_described_by_the_contract() throws Exception {
        register(uniqueEmail(), body("1998-04-12", true, true, "\"FEMALE\"", "\"69\"", true))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.birthDate").value("1998-04-12"))
                .andExpect(jsonPath("$.sex").value("FEMALE"))
                .andExpect(jsonPath("$.department").value("69"))
                .andExpect(jsonPath("$.showSexToInterlocutor").value(true))
                .andExpect(openApi().isValid(CONTRACT));
    }

    @Test
    void should_complete_the_first_sign_in_of_the_session() throws Exception {
        Cookie session = openSession();

        mockMvc.perform(post("/api/me/registration").with(csrf()).cookie(session)
                        .contentType(MediaType.APPLICATION_JSON).content(adultBody()))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/session").cookie(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.registrationCompleted").value(true));
    }

    @Test
    void should_refuse_a_person_under_18() throws Exception {
        String seventeen = LocalDate.ofInstant(clock.instant(), PARIS).minusYears(17).toString();

        register(uniqueEmail(), body(seventeen, true, true, "\"MALE\"", null, false))
                .andExpect(status().isUnprocessableContent())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("UNDERAGE"))
                .andExpect(content().string(not(containsString(seventeen))))
                .andExpect(openApi().isValid(CONTRACT));
    }

    @Test
    void should_refuse_unchecked_certification_and_terms() throws Exception {
        register(uniqueEmail(), body("1998-04-12", false, false, "\"MALE\"", null, false))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.violations[0].field").value("adultCertified"))
                .andExpect(jsonPath("$.violations[0].code").value("MUST_BE_TRUE"))
                .andExpect(jsonPath("$.violations[1].field").value("termsAccepted"))
                .andExpect(jsonPath("$.violations[1].code").value("MUST_BE_TRUE"))
                .andExpect(openApi().isValid(CONTRACT));
    }

    @Test
    void should_refuse_missing_fields_without_echoing_any_value() throws Exception {
        register(uniqueEmail(), "{\"department\":\"20\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.violations.length()").value(6))
                .andExpect(openApi().isValid(RESPONSE_CONTRACT));
    }

    @Test
    void should_refuse_a_second_registration() throws Exception {
        String email = uniqueEmail();
        register(email, adultBody()).andExpect(status().isCreated());

        register(email, adultBody())
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("ALREADY_REGISTERED"))
                .andExpect(openApi().isValid(CONTRACT));
    }

    @Test
    void should_require_a_session() throws Exception {
        mockMvc.perform(post("/api/me/registration").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(adultBody()))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("AUTHENTICATION_REQUIRED"));
    }

    private ResultActions register(String email, String body) throws Exception {
        return mockMvc.perform(registration(body).with(user(email)));
    }

    private static MockHttpServletRequestBuilder registration(String body) {
        return post("/api/me/registration").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(body);
    }

    private Cookie openSession() throws Exception {
        MagicLinkToken token = MagicLinkToken.generate();
        magicLinks.save(token.hash(), PendingMagicLink.issue(new EmailAddress(uniqueEmail()), clock.instant()), MagicLinkPolicy.VALIDITY);
        String setCookie = mockMvc.perform(post("/api/session").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"token\":\"" + token.value() + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getHeaders(HttpHeaders.SET_COOKIE).stream()
                .filter(cookie -> cookie.startsWith("__Host-SESSION="))
                .findFirst().orElseThrow();
        return new Cookie("__Host-SESSION", setCookie.substring(setCookie.indexOf('=') + 1, setCookie.indexOf(';')));
    }

    private static String adultBody() {
        return body("1998-04-12", true, true, "\"UNDISCLOSED\"", null, false);
    }

    private static String body(String birthDate, boolean adultCertified, boolean termsAccepted, String sex,
            String department, boolean showSex) {
        return "{\"birthDate\":\"" + birthDate + "\",\"adultCertified\":" + adultCertified
                + ",\"termsAccepted\":" + termsAccepted + ",\"sex\":" + sex
                + (department == null ? "" : ",\"department\":" + department)
                + ",\"showSexToInterlocutor\":" + showSex + "}";
    }

    private static String uniqueEmail() {
        return "registration-" + UUID.randomUUID() + "@example.org";
    }
}
