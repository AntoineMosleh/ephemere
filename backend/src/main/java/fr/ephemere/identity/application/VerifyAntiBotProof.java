package fr.ephemere.identity.application;

import fr.ephemere.identity.antibot.AntiBotVerification;
import fr.ephemere.identity.application.port.AntiBotChallenges;
import fr.ephemere.identity.application.port.SolvedChallengeRegistry;
import java.time.Clock;

public class VerifyAntiBotProof implements AntiBotVerification {

    public VerifyAntiBotProof(AntiBotChallenges challenges, SolvedChallengeRegistry registry, Clock clock) {
    }

    @Override
    public void verify(String proof) {
        throw new UnsupportedOperationException("ticket #96");
    }
}
