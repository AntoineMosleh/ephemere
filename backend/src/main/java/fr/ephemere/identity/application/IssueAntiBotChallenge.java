package fr.ephemere.identity.application;

import static fr.ephemere.identity.domain.AntiBotPolicy.CHALLENGE_REQUEST_WINDOW;
import static fr.ephemere.identity.domain.AntiBotPolicy.MAX_CHALLENGE_REQUESTS_PER_WINDOW;
import static fr.ephemere.identity.domain.AntiBotPolicy.VALIDITY;

import fr.ephemere.identity.application.port.AntiBotChallenges;
import fr.ephemere.identity.application.port.RateLimiter;
import fr.ephemere.identity.application.port.RateLimiter.RateLimitDecision.Refused;
import fr.ephemere.identity.domain.AntiBotChallenge;
import java.time.Clock;
import org.springframework.stereotype.Service;

/** Issues a fresh challenge to a client, within a rate limit per client address. */
@Service
public class IssueAntiBotChallenge {

    private static final String RATE_LIMIT_KEY_PREFIX = "anti-bot-challenge:";

    private final RateLimiter rateLimiter;
    private final AntiBotChallenges challenges;
    private final Clock clock;

    public IssueAntiBotChallenge(RateLimiter rateLimiter, AntiBotChallenges challenges, Clock clock) {
        this.rateLimiter = rateLimiter;
        this.challenges = challenges;
        this.clock = clock;
    }

    /** The client address only keys the rate limit; the limiter never stores it in clear. */
    public AntiBotChallenge issue(String clientAddress) {
        if (rateLimiter.tryAcquire(RATE_LIMIT_KEY_PREFIX + clientAddress, MAX_CHALLENGE_REQUESTS_PER_WINDOW,
                CHALLENGE_REQUEST_WINDOW) instanceof Refused refused) {
            throw new TooManyAntiBotChallengeRequestsException(refused.retryAfter());
        }
        return challenges.issue(clock.instant().plus(VALIDITY));
    }
}
