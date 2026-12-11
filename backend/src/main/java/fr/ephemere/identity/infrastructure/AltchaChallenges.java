package fr.ephemere.identity.infrastructure;

import fr.ephemere.identity.application.port.AntiBotChallenges;
import fr.ephemere.identity.domain.AntiBotChallenge;
import fr.ephemere.identity.domain.AntiBotProof;
import fr.ephemere.identity.domain.SolvedChallenge;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import org.altcha.altcha.v2.Altcha;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

/**
 * Proof-of-work challenges of the ALTCHA library, version 2 (self-hosted, ADR 0008). The library checks the
 * solution, the HMAC signature and the expiry; it does not prevent reuse, which is the registry's job.
 * Neither the challenge nor the proof is ever logged.
 */
@Component
@EnableConfigurationProperties(AntiBotProperties.class)
class AltchaChallenges implements AntiBotChallenges {

    private static final String ALGORITHM = "PBKDF2/SHA-256";
    /** PBKDF2 iterations, as in the library example: no official recommendation could be checked (ticket #96). */
    private static final int COST = 5_000;
    /** Derived key length in bytes: the library default, written here so that verification can require it. */
    private static final int KEY_LENGTH = 32;
    private static final TypeReference<Map<String, Object>> JSON_OBJECT = new TypeReference<>() {
    };

    private final String secret;
    private final JsonMapper json;

    AltchaChallenges(AntiBotProperties properties, JsonMapper json) {
        this.secret = properties.challengeSecret();
        this.json = json;
    }

    @Override
    public AntiBotChallenge issue(Instant expiresAt) {
        try {
            Altcha.Challenge challenge = Altcha.createChallenge(new Altcha.CreateChallengeOptions()
                    .algorithm(ALGORITHM)
                    .cost(COST)
                    .keyLength(KEY_LENGTH)
                    .hmacSignatureSecret(secret)
                    .expiresAt(expiresAt.getEpochSecond()));
            return new AntiBotChallenge(json.readValue(challenge.toJson(), JSON_OBJECT), expiresAt);
        } catch (Exception exception) {
            throw new IllegalStateException("Could not create an anti-bot challenge", exception);
        }
    }

    @Override
    public Optional<SolvedChallenge> verify(AntiBotProof proof) {
        try {
            Altcha.Challenge challenge = Altcha.parsePayload(proof.value()).challenge();
            // The proof carries its own computing parameters: refuse any that this server does not issue
            // before computing anything, so that a proof cannot make verification arbitrarily expensive.
            if (!isIssuedHere(challenge.parameters())) {
                return Optional.empty();
            }
            if (!Altcha.verifySolution(proof.value(), secret, Altcha.pbkdf2()).verified()) {
                return Optional.empty();
            }
            Number expiresAt = challenge.parameters().expiresAt();
            if (expiresAt == null) {
                return Optional.empty();
            }
            return Optional.of(new SolvedChallenge(challenge.signature(), Instant.ofEpochSecond(expiresAt.longValue())));
        } catch (Exception malformed) {
            // Malformed proof: refused like any other, and never logged, since it comes from the client.
            return Optional.empty();
        }
    }

    private static boolean isIssuedHere(Altcha.ChallengeParameters parameters) {
        return ALGORITHM.equals(parameters.algorithm()) && parameters.cost() == COST
                && parameters.keyLength() == KEY_LENGTH;
    }
}
