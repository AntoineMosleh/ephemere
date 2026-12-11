package fr.ephemere.identity.application;

import fr.ephemere.identity.application.port.MagicLinkStore;
import fr.ephemere.identity.domain.EmailAddress;
import fr.ephemere.identity.domain.MagicLinkToken;
import fr.ephemere.identity.domain.PendingMagicLink;
import java.time.Clock;
import org.springframework.stereotype.Service;

/**
 * Uses a magic link and tells whom it signs in. The link is taken out of the store first:
 * a second use, even simultaneous, finds nothing. Opening the session belongs to ticket #53.
 */
@Service
public class UseMagicLink {

    private final MagicLinkStore store;
    private final Clock clock;

    public UseMagicLink(MagicLinkStore store, Clock clock) {
        this.store = store;
        this.clock = clock;
    }

    public EmailAddress use(MagicLinkToken token) {
        PendingMagicLink link = store.take(token.hash()).orElseThrow(InvalidMagicLinkException::new);
        if (link.isExpiredAt(clock.instant())) {
            throw new InvalidMagicLinkException();
        }
        return link.address();
    }
}
