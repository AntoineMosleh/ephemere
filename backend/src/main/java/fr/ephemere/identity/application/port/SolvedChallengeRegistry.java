package fr.ephemere.identity.application.port;

import fr.ephemere.identity.domain.SolvedChallenge;
import java.time.Duration;

/** Remembers solved challenges until they expire, so that each one is accepted only once. */
public interface SolvedChallengeRegistry {

    /** Returns true only the first time a challenge is marked. */
    boolean markUsed(SolvedChallenge challenge, Duration timeToLive);
}
