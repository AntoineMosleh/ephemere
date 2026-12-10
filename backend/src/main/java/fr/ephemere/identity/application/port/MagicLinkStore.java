package fr.ephemere.identity.application.port;

import fr.ephemere.identity.domain.MagicLinkTokenHash;
import fr.ephemere.identity.domain.PendingMagicLink;
import java.time.Duration;
import java.util.Optional;

/** Keeps pending magic links until they are used or expire. Stores the token hash, never the token. */
public interface MagicLinkStore {

    /** {@code timeToLive} only cleans up: the expiry of the link itself is checked against its {@code expiresAt}. */
    void save(MagicLinkTokenHash hash, PendingMagicLink link, Duration timeToLive);

    /** Removes and returns the link in one atomic step, so that it can be taken only once. */
    Optional<PendingMagicLink> take(MagicLinkTokenHash hash);
}
