package fr.ephemere.identity.web;

import static com.atlassian.oai.validator.mockmvc.OpenApiValidationMatchers.openApi;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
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
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.util.Base64;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/** Server-side session in Redis, its cookie and CSRF (ADR 0004, ADR 0015, ticket #53). */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class SessionApiTests {

    private static final String CONTRACT = "../contracts/openapi.yaml";
    /** For requests that break the contract on purpose: only the response is checked against it. */
    private static final OpenApiInteractionValidator RESPONSE_CONTRACT = OpenApiInteractionValidator
            .createForSpecificationUrl(CONTRACT)
            .withLevelResolver(LevelResolver.create().withLevel("validation.request", ValidationReport.Level.IGNORE).build())
            .build();
    private static final String SESSION_COOKIE = "__Host-SESSION";
    private static final String SESSION_KEY_PREFIX = "identity:session:sessions:";

    private final MockMvc mockMvc;
    private final MagicLinkStore magicLinks;
    private final Clock clock;
    private final StringRedisTemplate redis;

    @Autowired
    SessionApiTests(MockMvc mockMvc, MagicLinkStore magicLinks, Clock clock, StringRedisTemplate redis) {
        this.mockMvc = mockMvc;
        this.magicLinks = magicLinks;
        this.clock = clock;
        this.redis = redis;
    }

    @Test
    void should_open_a_session_with_a_valid_magic_link_as_described_by_the_contract() throws Exception {
        openSession(pendingToken())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.registrationCompleted").value(false))
                .andExpect(openApi().isValid(CONTRACT));
    }

    @Test
    void should_carry_the_session_in_a_host_cookie_that_javascript_cannot_read() throws Exception {
        String cookie = setCookie(openSession(pendingToken()).andReturn().getResponse(), SESSION_COOKIE);

        assertThat(cookie)
                .contains("Path=/", "Secure", "HttpOnly", "SameSite=Strict")
                .doesNotContainIgnoringCase("Domain=");
    }

    @Test
    void should_recognise_the_session_on_later_requests() throws Exception {
        Cookie session = sessionCookie(openSession(pendingToken()).andReturn().getResponse());

        mockMvc.perform(get("/api/session").cookie(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.registrationCompleted").value(false))
                .andExpect(openApi().isValid(CONTRACT));
    }

    @Test
    void should_refuse_a_magic_link_that_is_unknown_used_or_expired() throws Exception {
        MagicLinkToken token = pendingToken();
        openSession(token).andExpect(status().isOk());

        openSession(token)
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("MAGIC_LINK_INVALID"))
                .andExpect(openApi().isValid(CONTRACT));
    }

    @Test
    void should_refuse_a_missing_token() throws Exception {
        mockMvc.perform(post("/api/session").with(csrf()).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.violations[0].field").value("token"))
                .andExpect(jsonPath("$.violations[0].code").value("REQUIRED"))
                .andExpect(openApi().isValid(RESPONSE_CONTRACT));
    }

    @Test
    void should_refuse_a_state_changing_request_without_csrf_token() throws Exception {
        mockMvc.perform(post("/api/session").contentType(MediaType.APPLICATION_JSON).content(body(pendingToken())))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("CSRF_TOKEN_INVALID"))
                .andExpect(openApi().isValid(CONTRACT));
    }

    @Test
    void should_refuse_to_close_a_session_without_csrf_token() throws Exception {
        Cookie session = sessionCookie(openSession(pendingToken()).andReturn().getResponse());

        mockMvc.perform(delete("/api/session").cookie(session))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("CSRF_TOKEN_INVALID"));
        mockMvc.perform(get("/api/session").cookie(session)).andExpect(status().isOk());
    }

    @Test
    void should_accept_the_csrf_token_the_way_angular_sends_it() throws Exception {
        MockHttpServletResponse firstPage = mockMvc.perform(get("/api/version")).andReturn().getResponse();
        String csrfCookie = setCookie(firstPage, "XSRF-TOKEN");
        String csrfToken = cookieValue(csrfCookie);

        mockMvc.perform(post("/api/session")
                        .cookie(new Cookie("XSRF-TOKEN", csrfToken))
                        .header("X-XSRF-TOKEN", csrfToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(pendingToken())))
                .andExpect(status().isOk());
    }

    @Test
    void should_give_the_csrf_token_in_a_cookie_that_only_the_same_site_sends() throws Exception {
        String csrfCookie = setCookie(mockMvc.perform(get("/api/version")).andReturn().getResponse(), "XSRF-TOKEN");

        // Angular reads this cookie to copy it into a header: it cannot be HttpOnly, by design.
        assertThat(csrfCookie).contains("Path=/", "Secure", "SameSite=Strict").doesNotContain("HttpOnly");
    }

    @Test
    void should_require_a_session() throws Exception {
        mockMvc.perform(get("/api/session"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("AUTHENTICATION_REQUIRED"))
                .andExpect(openApi().isValid(CONTRACT));
    }

    @Test
    void should_deny_by_default_any_route_that_is_not_explicitly_public() throws Exception {
        mockMvc.perform(get("/api/me/profile"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("AUTHENTICATION_REQUIRED"));
        mockMvc.perform(get("/api/no-such-route"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void should_close_the_session_and_clear_its_cookie() throws Exception {
        Cookie session = sessionCookie(openSession(pendingToken()).andReturn().getResponse());

        MockHttpServletResponse closing = mockMvc.perform(delete("/api/session").with(csrf()).cookie(session))
                .andExpect(status().isNoContent())
                .andExpect(openApi().isValid(CONTRACT))
                .andReturn().getResponse();

        assertThat(setCookie(closing, SESSION_COOKIE)).contains("Max-Age=0");
        mockMvc.perform(get("/api/session").cookie(session)).andExpect(status().isUnauthorized());
    }

    @Test
    void should_renew_the_session_identifier_when_signing_in_again() throws Exception {
        Cookie first = sessionCookie(openSession(pendingToken()).andReturn().getResponse());

        Cookie second = sessionCookie(mockMvc.perform(post("/api/session").with(csrf()).cookie(first)
                        .contentType(MediaType.APPLICATION_JSON).content(body(pendingToken())))
                .andExpect(status().isOk())
                .andReturn().getResponse());

        assertThat(second.getValue()).isNotEqualTo(first.getValue());
        mockMvc.perform(get("/api/session").cookie(first)).andExpect(status().isUnauthorized());
    }

    @Test
    void should_expire_the_session_after_24_hours_of_inactivity() throws Exception {
        Cookie session = sessionCookie(openSession(pendingToken()).andReturn().getResponse());

        Long secondsToLive = redis.getExpire(SESSION_KEY_PREFIX + sessionId(session), TimeUnit.SECONDS);

        assertThat(Duration.ofSeconds(secondsToLive)).isBetween(Duration.ofHours(24).minusMinutes(1), Duration.ofHours(24));
    }

    @Test
    void should_store_the_session_in_redis_as_json_not_as_java_serialization() throws Exception {
        Cookie session = sessionCookie(openSession(pendingToken()).andReturn().getResponse());

        Object securityContext = redis.opsForHash()
                .get(SESSION_KEY_PREFIX + sessionId(session), "sessionAttr:SPRING_SECURITY_CONTEXT");

        assertThat(securityContext).asString().startsWith("{");
    }

    private org.springframework.test.web.servlet.ResultActions openSession(MagicLinkToken token) throws Exception {
        return mockMvc.perform(sessionOpening(token));
    }

    private static MockHttpServletRequestBuilder sessionOpening(MagicLinkToken token) {
        return post("/api/session").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(body(token));
    }

    private MagicLinkToken pendingToken() {
        MagicLinkToken token = MagicLinkToken.generate();
        EmailAddress address = new EmailAddress("session-" + UUID.randomUUID() + "@example.org");
        magicLinks.save(token.hash(), PendingMagicLink.issue(address, clock.instant()), MagicLinkPolicy.VALIDITY);
        return token;
    }

    private static String body(MagicLinkToken token) {
        return "{\"token\":\"" + token.value() + "\"}";
    }

    private static Cookie sessionCookie(MockHttpServletResponse response) {
        return new Cookie(SESSION_COOKIE, cookieValue(setCookie(response, SESSION_COOKIE)));
    }

    private static String setCookie(MockHttpServletResponse response, String name) {
        List<String> cookies = response.getHeaders(HttpHeaders.SET_COOKIE);
        return cookies.stream()
                .filter(cookie -> cookie.startsWith(name + "="))
                .reduce((first, last) -> last)
                .orElseThrow(() -> new AssertionError("No " + name + " cookie in " + cookies));
    }

    private static String cookieValue(String setCookie) {
        return setCookie.substring(setCookie.indexOf('=') + 1, setCookie.indexOf(';'));
    }

    /** Spring Session encodes the session identifier in base64 inside the cookie. */
    private static String sessionId(Cookie session) {
        return new String(Base64.getDecoder().decode(session.getValue()), StandardCharsets.UTF_8);
    }
}
