package fr.ephemere.identity.application;

import fr.ephemere.identity.antibot.AntiBotChallengeFailedException;
import fr.ephemere.identity.antibot.AntiBotVerification;
import fr.ephemere.identity.application.port.AntiBotChallenges;
import fr.ephemere.identity.application.port.SolvedChallengeRegistry;
import fr.ephemere.identity.domain.AntiBotProof;
import fr.ephemere.identity.domain.SolvedChallenge;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import org.springframework.stereotype.Service;

/**
 * Accepts a solved challenge once. The expiry is checked again with the server clock, and the challenge is
 * remembered until it expires: after that, its signature check fails anyway.
 */
@Service
public class VerifyAntiBotProof implements AntiBotVerification {

    private final AntiBotChallenges challenges;
    private final SolvedChallengeRegistry registry;
    private final Clock clock;

    public VerifyAntiBotProof(AntiBotChallenges challenges, SolvedChallengeRegistry registry, Clock clock) {
        this.challenges = challenges;
        this.registry = registry;
        this.clock = clock;
    }

    @Override
    public void verify(String proof) {
        Instant now = clock.instant();
        SolvedChallenge solved = AntiBotProof.of(proof)
                .flatMap(challenges::verify)
                .filter(challenge -> !challenge.isExpiredAt(now))
                .orElseThrow(AntiBotChallengeFailedException::new);
        if (!registry.markUsed(solved, Duration.between(now, solved.expiresAt()))) {
            throw new AntiBotChallengeFailedException();
        }
    }
}
