package fr.ephemere.identity.application;

import fr.ephemere.identity.application.port.AntiBotChallenges;
import fr.ephemere.identity.application.port.RateLimiter;
import fr.ephemere.identity.domain.AntiBotChallenge;
import java.time.Clock;

public class IssueAntiBotChallenge {

    public IssueAntiBotChallenge(RateLimiter rateLimiter, AntiBotChallenges challenges, Clock clock) {
    }

    public AntiBotChallenge issue(String clientAddress) {
        throw new UnsupportedOperationException("ticket #96");
    }
}
