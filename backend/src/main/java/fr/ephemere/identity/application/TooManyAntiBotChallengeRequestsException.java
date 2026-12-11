package fr.ephemere.identity.application;

import java.time.Duration;

public class TooManyAntiBotChallengeRequestsException extends RuntimeException {

    public TooManyAntiBotChallengeRequestsException(Duration retryAfter) {
    }

    public Duration retryAfter() {
        return null;
    }
}
