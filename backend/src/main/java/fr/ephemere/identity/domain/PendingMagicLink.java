package fr.ephemere.identity.domain;

import java.time.Instant;

/** A magic link sent and not used yet: whom it signs in, and until when (ADR 0015). */
public record PendingMagicLink(EmailAddress address, Instant expiresAt) {

    public static PendingMagicLink issue(EmailAddress address, Instant issuedAt) {
        return new PendingMagicLink(address, issuedAt.plus(MagicLinkPolicy.VALIDITY));
    }

    public boolean isExpiredAt(Instant instant) {
        return !instant.isBefore(expiresAt);
    }
}
