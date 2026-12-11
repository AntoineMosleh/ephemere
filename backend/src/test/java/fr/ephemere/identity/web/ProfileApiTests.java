package fr.ephemere.identity.web;

import static com.atlassian.oai.validator.mockmvc.OpenApiValidationMatchers.openApi;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** Reading and changing one's own profile (SPEC §4.1, ticket #55), through a real session. */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class ProfileApiTests {

    private static final String CONTRACT = "../contracts/openapi.yaml";
    /** For requests that break the contract on purpose: only the response is checked against it. */
    private static final OpenApiInteractionValidator RESPONSE_CONTRACT = OpenApiInteractionValidator
            .createForSpecificationUrl(CONTRACT)
            .withLevelResolver(LevelResolver.create().withLevel("validation.request", ValidationReport.Level.IGNORE).build())
            .build();

    private final MockMvc mockMvc;
    private final MagicLinkStore magicLinks;
    private final Clock clock;

    @Autowired
    ProfileApiTests(MockMvc mockMvc, MagicLinkStore magicLinks, Clock clock) {
        this.mockMvc = mockMvc;
        this.magicLinks = magicLinks;
        this.clock = clock;
    }

    @Test
    void should_give_the_registered_person_their_own_profile() throws Exception {
        Cookie session = registered("\"69\"");

        mockMvc.perform(get("/api/me/profile").cookie(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.birthDate").value("1998-04-12"))
                .andExpect(jsonPath("$.sex").value("FEMALE"))
                .andExpect(jsonPath("$.department").value("69"))
                .andExpect(jsonPath("$.showSexToInterlocutor").value(false))
                .andExpect(jsonPath("$.email").doesNotExist())
                .andExpect(openApi().isValid(CONTRACT));
    }

    @Test
    void should_change_the_department_and_the_display_choice() throws Exception {
        Cookie session = registered("\"69\"");

        update(session, "{\"department\":\"2A\",\"showSexToInterlocutor\":true}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.department").value("2A"))
                .andExpect(jsonPath("$.showSexToInterlocutor").value(true))
                .andExpect(jsonPath("$.sex").value("FEMALE"))
                .andExpect(openApi().isValid(CONTRACT));

        mockMvc.perform(get("/api/me/profile").cookie(session)).andExpect(jsonPath("$.department").value("2A"));
    }

    @Test
    void should_remove_the_department_absent_from_the_body() throws Exception {
        Cookie session = registered("\"69\"");

        update(session, "{\"showSexToInterlocutor\":false}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.department").doesNotExist());

        mockMvc.perform(get("/api/me/profile").cookie(session)).andExpect(jsonPath("$.department").doesNotExist());
    }

    @Test
    void should_require_the_display_choice() throws Exception {
        update(registered(null), "{\"department\":\"69\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.violations[0].field").value("showSexToInterlocutor"))
                .andExpect(jsonPath("$.violations[0].code").value("REQUIRED"))
                .andExpect(openApi().isValid(RESPONSE_CONTRACT));
    }

    @Test
    void should_refuse_a_department_that_does_not_exist_without_echoing_it() throws Exception {
        update(registered(null), "{\"department\":\"20\",\"showSexToInterlocutor\":false}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.violations[0].field").value("department"))
                .andExpect(jsonPath("$.violations[0].code").value("INVALID_FORMAT"))
                .andExpect(content().string(not(containsString("\"20\""))))
                .andExpect(openApi().isValid(RESPONSE_CONTRACT));
    }

    @Test
    void should_refuse_to_change_the_sex_and_change_nothing() throws Exception {
        Cookie session = registered("\"69\"");

        update(session, "{\"department\":\"2A\",\"showSexToInterlocutor\":true,\"sex\":\"MALE\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.violations[0].field").value("sex"))
                .andExpect(jsonPath("$.violations[0].code").value("INVALID_FORMAT"))
                .andExpect(content().string(not(containsString("MALE"))))
                .andExpect(openApi().isValid(RESPONSE_CONTRACT));

        mockMvc.perform(get("/api/me/profile").cookie(session))
                .andExpect(jsonPath("$.sex").value("FEMALE"))
                .andExpect(jsonPath("$.department").value("69"))
                .andExpect(jsonPath("$.showSexToInterlocutor").value(false));
    }

    @Test
    void should_refuse_to_change_the_birth_date() throws Exception {
        update(registered(null), "{\"showSexToInterlocutor\":false,\"birthDate\":\"1980-01-01\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.violations[0].field").value("birthDate"))
                .andExpect(content().string(not(containsString("1980"))));
    }

    @Test
    void should_require_a_completed_first_sign_in() throws Exception {
        Cookie session = openSession(uniqueEmail());

        mockMvc.perform(get("/api/me/profile").cookie(session))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("REGISTRATION_REQUIRED"))
                .andExpect(openApi().isValid(CONTRACT));
        update(session, "{\"showSexToInterlocutor\":false}")
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("REGISTRATION_REQUIRED"));
    }

    @Test
    void should_require_a_session() throws Exception {
        mockMvc.perform(get("/api/me/profile"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("AUTHENTICATION_REQUIRED"));
        mockMvc.perform(patch("/api/me/profile").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"showSexToInterlocutor\":false}"))
                .andExpect(status().isUnauthorized());
    }

    private ResultActions update(Cookie session, String body) throws Exception {
        return mockMvc.perform(patch("/api/me/profile").with(csrf()).cookie(session)
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }

    /** A session whose first sign-in is completed: born 1998-04-12, female, not shown. */
    private Cookie registered(String department) throws Exception {
        Cookie session = openSession(uniqueEmail());
        mockMvc.perform(post("/api/me/registration").with(csrf()).cookie(session).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"birthDate\":\"1998-04-12\",\"adultCertified\":true,\"termsAccepted\":true,"
                                + "\"sex\":\"FEMALE\"" + (department == null ? "" : ",\"department\":" + department)
                                + ",\"showSexToInterlocutor\":false}"))
                .andExpect(status().isCreated());
        return session;
    }

    private Cookie openSession(String email) throws Exception {
        MagicLinkToken token = MagicLinkToken.generate();
        magicLinks.save(token.hash(), PendingMagicLink.issue(new EmailAddress(email), clock.instant()), MagicLinkPolicy.VALIDITY);
        String setCookie = mockMvc.perform(post("/api/session").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"token\":\"" + token.value() + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getHeaders(HttpHeaders.SET_COOKIE).stream()
                .filter(cookie -> cookie.startsWith("__Host-SESSION="))
                .findFirst().orElseThrow();
        return new Cookie("__Host-SESSION", setCookie.substring(setCookie.indexOf('=') + 1, setCookie.indexOf(';')));
    }

    private static String uniqueEmail() {
        return "profile-" + UUID.randomUUID() + "@example.org";
    }
}
