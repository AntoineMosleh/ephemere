package fr.ephemere.identity.application;

import static fr.ephemere.identity.domain.MagicLinkPolicy.MAX_REQUESTS_PER_WINDOW;
import static fr.ephemere.identity.domain.MagicLinkPolicy.REQUEST_WINDOW;
import static fr.ephemere.identity.domain.MagicLinkPolicy.VALIDITY;

import fr.ephemere.identity.application.port.MagicLinkSender;
import fr.ephemere.identity.application.port.MagicLinkStore;
import fr.ephemere.identity.application.port.RateLimiter;
import fr.ephemere.identity.application.port.RateLimiter.RateLimitDecision.Refused;
import fr.ephemere.identity.domain.EmailAddress;
import fr.ephemere.identity.domain.MagicLinkToken;
import fr.ephemere.identity.domain.PendingMagicLink;
import java.time.Clock;
import org.springframework.stereotype.Service;

/**
 * Sends a magic link to any well-formed address, whether it has an account or not:
 * the outcome never tells who is registered.
 */
@Service
public class RequestMagicLink {

    private static final String RATE_LIMIT_KEY_PREFIX = "magic-link:";

    private final RateLimiter rateLimiter;
    private final MagicLinkStore store;
    private final MagicLinkSender sender;
    private final Clock clock;

    public RequestMagicLink(RateLimiter rateLimiter, MagicLinkStore store, MagicLinkSender sender, Clock clock) {
        this.rateLimiter = rateLimiter;
        this.store = store;
        this.sender = sender;
        this.clock = clock;
    }

    public void request(EmailAddress address) {
        if (rateLimiter.tryAcquire(RATE_LIMIT_KEY_PREFIX + address.value(), MAX_REQUESTS_PER_WINDOW, REQUEST_WINDOW)
                instanceof Refused refused) {
            throw new TooManyMagicLinkRequestsException(refused.retryAfter());
        }
        MagicLinkToken token = MagicLinkToken.generate();
        store.save(token.hash(), PendingMagicLink.issue(address, clock.instant()), VALIDITY);
        sender.send(address, token);
    }
}
