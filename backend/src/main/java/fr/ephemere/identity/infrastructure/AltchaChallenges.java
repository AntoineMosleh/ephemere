package fr.ephemere.identity.infrastructure;

import fr.ephemere.identity.application.port.AntiBotChallenges;
import fr.ephemere.identity.domain.AntiBotChallenge;
import fr.ephemere.identity.domain.AntiBotProof;
import fr.ephemere.identity.domain.SolvedChallenge;
import java.time.Instant;
import java.util.Optional;
import tools.jackson.databind.json.JsonMapper;

class AltchaChallenges implements AntiBotChallenges {

    AltchaChallenges(AntiBotProperties properties, JsonMapper json) {
    }

    @Override
    public AntiBotChallenge issue(Instant expiresAt) {
        throw new UnsupportedOperationException("ticket #96");
    }

    @Override
    public Optional<SolvedChallenge> verify(AntiBotProof proof) {
        throw new UnsupportedOperationException("ticket #96");
    }
}
