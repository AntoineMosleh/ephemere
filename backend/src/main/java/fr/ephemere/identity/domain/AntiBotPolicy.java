package fr.ephemere.identity.domain;

import java.time.Duration;

/** Rules of the anti-bot challenge (S9, ticket #96). */
public final class AntiBotPolicy {

    /** A challenge must be solved and used within this time. */
    public static final Duration VALIDITY = Duration.ofMinutes(20);

    /** A client may ask for this many challenges per window, so that challenges cannot be stockpiled. */
    public static final int MAX_CHALLENGE_REQUESTS_PER_WINDOW = 30;

    public static final Duration CHALLENGE_REQUEST_WINDOW = Duration.ofMinutes(1);

    /** Longer proofs are refused before any parsing, which bounds the cost of a verification. */
    public static final int MAX_PROOF_LENGTH = 4096;

    private AntiBotPolicy() {
    }
}
