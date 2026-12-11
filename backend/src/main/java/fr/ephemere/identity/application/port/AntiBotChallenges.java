package fr.ephemere.identity.application.port;

import fr.ephemere.identity.domain.AntiBotChallenge;
import fr.ephemere.identity.domain.AntiBotProof;
import fr.ephemere.identity.domain.SolvedChallenge;
import java.time.Instant;
import java.util.Optional;

public interface AntiBotChallenges {

    AntiBotChallenge issue(Instant expiresAt);

    Optional<SolvedChallenge> verify(AntiBotProof proof);
}
