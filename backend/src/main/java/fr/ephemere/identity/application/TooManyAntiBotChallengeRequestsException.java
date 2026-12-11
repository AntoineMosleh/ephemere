package fr.ephemere.identity.application;

import java.time.Duration;

/** Too many anti-bot challenges requested by one client (ADR 0015). Carries no client address. */
public class TooManyAntiBotChallengeRequestsException extends RuntimeException {

    private final Duration retryAfter;

    public TooManyAntiBotChallengeRequestsException(Duration retryAfter) {
        super("Too many anti-bot challenge requests, retry after " + retryAfter);
        this.retryAfter = retryAfter;
    }

    public Duration retryAfter() {
        return retryAfter;
    }
}
