package fr.ephemere.identity.domain;

import java.time.Instant;

/** A challenge whose solution has been verified, identified by its unique signature. */
public record SolvedChallenge(String signature, Instant expiresAt) {

    public boolean isExpiredAt(Instant now) {
        return !now.isBefore(expiresAt);
    }
}
