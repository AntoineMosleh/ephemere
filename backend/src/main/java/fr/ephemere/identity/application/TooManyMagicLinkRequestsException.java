package fr.ephemere.identity.application;

import java.time.Duration;

/** Too many magic links requested for one address (ADR 0015). Carries no address. */
public class TooManyMagicLinkRequestsException extends RuntimeException {

    private final Duration retryAfter;

    public TooManyMagicLinkRequestsException(Duration retryAfter) {
        super("Too many magic link requests, retry after " + retryAfter);
        this.retryAfter = retryAfter;
    }

    public Duration retryAfter() {
        return retryAfter;
    }
}
