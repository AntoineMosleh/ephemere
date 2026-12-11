package fr.ephemere.identity.application.port;

import fr.ephemere.identity.domain.AntiBotChallenge;
import fr.ephemere.identity.domain.AntiBotProof;
import fr.ephemere.identity.domain.SolvedChallenge;
import java.time.Instant;
import java.util.Optional;

/** Proof-of-work challenges, signed so that nobody but the server can issue one. */
public interface AntiBotChallenges {

    AntiBotChallenge issue(Instant expiresAt);

    /** Returns the solved challenge if the solution and the signature are valid, whatever went wrong otherwise. */
    Optional<SolvedChallenge> verify(AntiBotProof proof);
}
