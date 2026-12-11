package fr.ephemere.identity.application.port;

import fr.ephemere.identity.domain.SolvedChallenge;
import java.time.Duration;

public interface SolvedChallengeRegistry {

    boolean markUsed(SolvedChallenge challenge, Duration timeToLive);
}
