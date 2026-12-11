package fr.ephemere.identity.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

import fr.ephemere.identity.AntiBotSolver;
import fr.ephemere.identity.domain.AntiBotChallenge;
import fr.ephemere.identity.domain.AntiBotProof;
import fr.ephemere.identity.domain.SolvedChallenge;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;
import org.altcha.altcha.v2.Altcha;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

class AltchaChallengesTests {

    private static final String SECRET = "test-only-anti-bot-challenge-secret-0123456789";
    private static final Instant EXPIRES_AT = Instant.now().plus(20, ChronoUnit.MINUTES).truncatedTo(ChronoUnit.SECONDS);

    private static final JsonMapper JSON = JsonMapper.builder().build();
    private static final TypeReference<Map<String, Object>> JSON_OBJECT = new TypeReference<>() {
    };

    private final AltchaChallenges challenges = new AltchaChallenges(new AntiBotProperties(SECRET), JSON);

    @Test
    void should_issue_a_signed_challenge_expiring_at_the_requested_time() {
        AntiBotChallenge challenge = challenges.issue(EXPIRES_AT);

        assertThat(challenge.content()).containsKeys("parameters", "signature");
        assertThat(challenge.expiresAt()).isEqualTo(EXPIRES_AT);
    }

    @Test
    void should_issue_a_different_challenge_each_time() {
        assertThat(challenges.issue(EXPIRES_AT).content()).isNotEqualTo(challenges.issue(EXPIRES_AT).content());
    }

    @Test
    void should_verify_a_solved_challenge_and_identify_it_by_its_signature() {
        AntiBotChallenge challenge = challenges.issue(EXPIRES_AT);

        SolvedChallenge solved = challenges.verify(proof(AntiBotSolver.solve(challenge.content()))).orElseThrow();

        assertThat(solved).isEqualTo(new SolvedChallenge((String) challenge.content().get("signature"), EXPIRES_AT));
    }

    @Test
    void should_refuse_a_wrong_solution() {
        AntiBotChallenge challenge = challenges.issue(EXPIRES_AT);

        assertThat(challenges.verify(proof(AntiBotSolver.wrongSolution(challenge.content())))).isEmpty();
    }

    @Test
    void should_refuse_a_challenge_signed_with_another_secret() {
        AltchaChallenges forger = new AltchaChallenges(
                new AntiBotProperties("another-secret-of-a-forger-0123456789abcdef"), JsonMapper.builder().build());
        AntiBotChallenge forged = forger.issue(EXPIRES_AT);

        assertThat(challenges.verify(proof(AntiBotSolver.solve(forged.content())))).isEmpty();
    }

    @Test
    void should_refuse_an_expired_challenge() {
        AntiBotChallenge challenge = challenges.issue(Instant.now().minusSeconds(1).truncatedTo(ChronoUnit.SECONDS));

        assertThat(challenges.verify(proof(AntiBotSolver.solve(challenge.content())))).isEmpty();
    }

    @Test
    void should_refuse_a_proof_that_is_not_an_altcha_payload() {
        assertThat(challenges.verify(proof("bm90LWpzb24="))).isEmpty();
        assertThat(challenges.verify(proof("e30="))).isEmpty();
    }

    @ParameterizedTest
    @CsvSource({"cost, 1000000000", "keyLength, 1000000000", "algorithm, PBKDF2/SHA-512"})
    void should_refuse_computing_parameters_other_than_those_it_issues_without_computing_them(String parameter,
            String value) {
        Map<String, Object> tampered = withParameter(challenges.issue(EXPIRES_AT).content(), parameter, value);
        AntiBotProof proof = proof(AntiBotSolver.wrongSolution(tampered));

        assertTimeoutPreemptively(Duration.ofSeconds(1), () -> assertThat(challenges.verify(proof)).isEmpty());
    }

    @ParameterizedTest
    @CsvSource({"cost, 1000000000", "keyLength, 1000000000", "algorithm, PBKDF2/SHA-512"})
    void should_refuse_a_signed_challenge_whose_computing_parameters_are_not_its_own_without_computing_them(
            String parameter, String value) throws Exception {
        Altcha.CreateChallengeOptions options = new Altcha.CreateChallengeOptions()
                .algorithm("PBKDF2/SHA-256").cost(5_000).hmacSignatureSecret(SECRET)
                .expiresAt(EXPIRES_AT.getEpochSecond());
        switch (parameter) {
            case "cost" -> options.cost(Integer.parseInt(value));
            case "keyLength" -> options.keyLength(Integer.parseInt(value));
            default -> options.algorithm(value);
        }
        Map<String, Object> signedElsewhere = JSON.readValue(Altcha.createChallenge(options).toJson(), JSON_OBJECT);
        AntiBotProof proof = proof(AntiBotSolver.wrongSolution(signedElsewhere));

        assertTimeoutPreemptively(Duration.ofSeconds(1), () -> assertThat(challenges.verify(proof)).isEmpty());
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> withParameter(Map<String, Object> challenge, String name, String value) {
        Map<String, Object> parameters = new HashMap<>((Map<String, Object>) challenge.get("parameters"));
        parameters.put(name, name.equals("algorithm") ? value : (Object) Integer.valueOf(value));
        Map<String, Object> tampered = new HashMap<>(challenge);
        tampered.put("parameters", parameters);
        return tampered;
    }

    private static AntiBotProof proof(String value) {
        return AntiBotProof.of(value).orElseThrow();
    }
}
