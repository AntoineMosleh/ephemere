package fr.ephemere.identity.application.port;

import fr.ephemere.identity.domain.EmailAddress;
import fr.ephemere.identity.domain.MagicLinkToken;

/** Delivers a magic link to its address. The token must never be logged. */
public interface MagicLinkSender {

    void send(EmailAddress to, MagicLinkToken token);
}
