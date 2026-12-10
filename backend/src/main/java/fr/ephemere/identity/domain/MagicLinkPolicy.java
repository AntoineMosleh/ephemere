package fr.ephemere.identity.domain;

import java.time.Duration;

/** Magic link rules of ADR 0015 and ticket #51. */
public final class MagicLinkPolicy {

    public static final Duration VALIDITY = Duration.ofMinutes(15);
    public static final int MAX_REQUESTS_PER_WINDOW = 3;
    public static final Duration REQUEST_WINDOW = Duration.ofMinutes(15);

    private MagicLinkPolicy() {
    }
}
