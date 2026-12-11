package fr.ephemere.identity.infrastructure;

import fr.ephemere.identity.application.port.SolvedChallengeRegistry;
import fr.ephemere.identity.domain.SolvedChallenge;
import java.time.Duration;
import org.springframework.stereotype.Component;

@Component
class RedisSolvedChallengeRegistry implements SolvedChallengeRegistry {

    @Override
    public boolean markUsed(SolvedChallenge challenge, Duration timeToLive) {
        throw new UnsupportedOperationException("ticket #96");
    }
}
