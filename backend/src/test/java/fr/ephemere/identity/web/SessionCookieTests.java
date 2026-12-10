package fr.ephemere.identity.web;

import static org.assertj.core.api.Assertions.assertThat;

import fr.ephemere.TestcontainersConfiguration;
import fr.ephemere.identity.application.port.MagicLinkStore;
import fr.ephemere.identity.domain.EmailAddress;
import fr.ephemere.identity.domain.MagicLinkPolicy;
import fr.ephemere.identity.domain.MagicLinkToken;
import fr.ephemere.identity.domain.PendingMagicLink;
import java.time.Clock;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;

/**
 * Cookie attributes as a browser receives them, from a real server (ADR 0004, ticket #53):
 * the mock servlet response does not render every attribute, such as SameSite.
 */
@Import(TestcontainersConfiguration.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
class SessionCookieTests {

    private final RestTestClient client;
    private final MagicLinkStore magicLinks;
    private final Clock clock;

    @Autowired
    SessionCookieTests(RestTestClient client, MagicLinkStore magicLinks, Clock clock) {
        this.client = client;
        this.magicLinks = magicLinks;
        this.clock = clock;
    }

    @Test
    void should_give_the_csrf_token_in_a_cookie_that_only_the_same_site_sends() {
        String csrfCookie = setCookie(firstVisit(), "XSRF-TOKEN");

        // Angular reads this cookie to copy it into a header: it cannot be HttpOnly, by design.
        assertThat(csrfCookie).contains("Path=/", "Secure", "SameSite=Strict").doesNotContain("HttpOnly");
    }

    @Test
    void should_open_a_session_with_the_csrf_token_sent_the_way_angular_sends_it() {
        String csrfToken = cookieValue(setCookie(firstVisit(), "XSRF-TOKEN"));

        HttpHeaders response = openSession(csrfToken);

        assertThat(setCookie(response, "__Host-SESSION")).isNotEmpty();
    }

    @Test
    void should_carry_the_session_in_a_host_cookie_that_javascript_cannot_read() {
        String csrfToken = cookieValue(setCookie(firstVisit(), "XSRF-TOKEN"));

        String sessionCookie = setCookie(openSession(csrfToken), "__Host-SESSION");

        assertThat(sessionCookie)
                .contains("Path=/", "Secure", "HttpOnly", "SameSite=Strict")
                .doesNotContainIgnoringCase("Domain=");
    }

    @Test
    void should_not_create_a_session_for_an_anonymous_visit() {
        assertThat(firstVisit().get(HttpHeaders.SET_COOKIE)).noneMatch(cookie -> cookie.startsWith("__Host-SESSION="));
    }

    private HttpHeaders firstVisit() {
        return client.get().uri("/api/version")
                .exchange()
                .expectStatus().isOk()
                .returnResult(String.class)
                .getResponseHeaders();
    }

    private HttpHeaders openSession(String csrfToken) {
        return client.post().uri("/api/session")
                .cookie("XSRF-TOKEN", csrfToken)
                .header("X-XSRF-TOKEN", csrfToken)
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"token\":\"" + pendingToken().value() + "\"}")
                .exchange()
                .expectStatus().isOk()
                .returnResult(String.class)
                .getResponseHeaders();
    }

    private MagicLinkToken pendingToken() {
        MagicLinkToken token = MagicLinkToken.generate();
        EmailAddress address = new EmailAddress("cookie-" + UUID.randomUUID() + "@example.org");
        magicLinks.save(token.hash(), PendingMagicLink.issue(address, clock.instant()), MagicLinkPolicy.VALIDITY);
        return token;
    }

    private static String setCookie(HttpHeaders headers, String name) {
        List<String> cookies = headers.getOrEmpty(HttpHeaders.SET_COOKIE);
        return cookies.stream()
                .filter(cookie -> cookie.startsWith(name + "="))
                .reduce((first, last) -> last)
                .orElseThrow(() -> new AssertionError("No " + name + " cookie in " + cookies));
    }

    private static String cookieValue(String setCookie) {
        return setCookie.substring(setCookie.indexOf('=') + 1, setCookie.indexOf(';'));
    }
}
