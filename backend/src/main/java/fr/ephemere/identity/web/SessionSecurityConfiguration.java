package fr.ephemere.identity.web;

import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.session.ChangeSessionIdAuthenticationStrategy;
import org.springframework.security.web.authentication.session.CompositeSessionAuthenticationStrategy;
import org.springframework.security.web.authentication.session.SessionAuthenticationStrategy;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfAuthenticationStrategy;
import org.springframework.security.web.csrf.CsrfFilter;
import org.springframework.session.web.http.CookieSerializer;
import org.springframework.session.web.http.DefaultCookieSerializer;

/**
 * Server-side session and CSRF (ADR 0004, ADR 0015). Every route requires a session,
 * except those listed as public here: a forgotten route is closed, not open.
 */
@Configuration(proxyBeanMethods = false)
class SessionSecurityConfiguration {

    /**
     * Actuator keeps its own deny-by-default (management.endpoints.access.default: none), tested by
     * ActuatorDefenceInDepthTests: only health is reachable, without session or cookie.
     */
    @Bean
    @Order(1)
    SecurityFilterChain actuatorSecurity(HttpSecurity http, ProblemResponses problems) {
        return http
                .securityMatcher("/actuator/**")
                .authorizeHttpRequests(requests -> requests.anyRequest().permitAll())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // CSRF stays on, as everywhere: reads are not checked, and nothing here needs a write.
                // The refusal is written here: forwarding it to /error would meet the session requirement.
                .exceptionHandling(errors -> errors.accessDeniedHandler(problems::accessDenied))
                .build();
    }

    @Bean
    @Order(2)
    SecurityFilterChain apiSecurity(HttpSecurity http, CookieCsrfTokenRepository csrfTokens,
            SecurityContextRepository securityContexts, ProblemResponses problems) {
        return http
                .authorizeHttpRequests(requests -> requests
                        .requestMatchers("/api/version").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/anti-bot-challenge").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/magic-links", "/api/session").permitAll()
                        .anyRequest().authenticated())
                // The SPA mode accepts the raw cookie value that Angular copies into the X-XSRF-TOKEN header.
                .csrf(csrf -> csrf.spa().csrfTokenRepository(csrfTokens))
                .addFilterAfter(new CsrfCookieFilter(), CsrfFilter.class)
                .securityContext(context -> context.securityContextRepository(securityContexts))
                .exceptionHandling(errors -> errors
                        .authenticationEntryPoint(problems::authenticationRequired)
                        .accessDeniedHandler(problems::accessDenied))
                // No saved request: an anonymous refusal must not create a session.
                .requestCache(AbstractHttpConfigurer::disable)
                // Signing in and out are API operations of IdentityController, not framework pages.
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .build();
    }

    /**
     * The session cookie of ADR 0004, declared here rather than through server.servlet.session.cookie,
     * which Spring Boot applies to embedded servers only. __Host- requires Secure and Path=/ without Domain,
     * so that no other subdomain can set it; HttpOnly keeps the session identifier away from JavaScript.
     */
    @Bean
    CookieSerializer sessionCookieSerializer() {
        DefaultCookieSerializer cookie = new DefaultCookieSerializer();
        cookie.setCookieName("__Host-SESSION");
        cookie.setCookiePath("/");
        cookie.setUseSecureCookie(true);
        cookie.setUseHttpOnlyCookie(true);
        cookie.setSameSite("Strict");
        return cookie;
    }

    /** The XSRF-TOKEN cookie of the contract: readable by Angular by design, but sent only by the same site. */
    @Bean
    CookieCsrfTokenRepository csrfTokenRepository() {
        CookieCsrfTokenRepository repository = CookieCsrfTokenRepository.withHttpOnlyFalse();
        repository.setCookieCustomizer(cookie -> cookie.path("/").secure(true).sameSite("Strict"));
        return repository;
    }

    @Bean
    SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

    /** On sign-in: a new session identifier (session fixation) and a new CSRF token. */
    @Bean
    SessionAuthenticationStrategy signInStrategy(CookieCsrfTokenRepository csrfTokens) {
        return new CompositeSessionAuthenticationStrategy(List.of(
                new ChangeSessionIdAuthenticationStrategy(),
                new CsrfAuthenticationStrategy(csrfTokens)));
    }
}
