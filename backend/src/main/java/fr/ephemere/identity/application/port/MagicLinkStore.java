package fr.ephemere.identity.application.port;

import fr.ephemere.identity.domain.EmailAddress;
import fr.ephemere.identity.domain.MagicLinkTokenHash;
import java.time.Duration;

/** Keeps pending magic links until they are used or expire. Stores the token hash, never the token. */
public interface MagicLinkStore {

    void save(MagicLinkTokenHash hash, EmailAddress address, Duration validity);
}
