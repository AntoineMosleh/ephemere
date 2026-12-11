package fr.ephemere.identity.web;

import fr.ephemere.identity.domain.EmailAddress;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.context.SecurityContextHolderStrategy;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.authentication.session.SessionAuthenticationStrategy;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * Opens and closes the server-side session of the current HTTP request (ADR 0004).
 * The generated controller interface gives no access to the request: it is read from the request context.
 */
@Component
class HttpSessions {

    private final SecurityContextHolderStrategy contexts = SecurityContextHolder.getContextHolderStrategy();
    private final SecurityContextRepository securityContexts;
    private final SessionAuthenticationStrategy signInStrategy;

    HttpSessions(SecurityContextRepository securityContexts, SessionAuthenticationStrategy signInStrategy) {
        this.securityContexts = securityContexts;
        this.signInStrategy = signInStrategy;
    }

    void signIn(EmailAddress address) {
        HttpServletRequest request = currentRequest().getRequest();
        HttpServletResponse response = currentRequest().getResponse();
        Authentication authentication = UsernamePasswordAuthenticationToken.authenticated(address.value(), null, List.of());
        signInStrategy.onAuthentication(authentication, request, response);
        SecurityContext context = contexts.createEmptyContext();
        context.setAuthentication(authentication);
        contexts.setContext(context);
        securityContexts.saveContext(context, request, response);
    }

    /** The person of the current session: every route but the public ones requires one. */
    EmailAddress signedInAddress() {
        return new EmailAddress(contexts.getContext().getAuthentication().getName());
    }

    void signOut() {
        new SecurityContextLogoutHandler().logout(
                currentRequest().getRequest(), currentRequest().getResponse(), contexts.getContext().getAuthentication());
    }

    private static ServletRequestAttributes currentRequest() {
        return (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
    }
}
