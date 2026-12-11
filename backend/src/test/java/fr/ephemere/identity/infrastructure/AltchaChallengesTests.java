package fr.ephemere.identity.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;

import fr.ephemere.identity.AntiBotSolver;
import fr.ephemere.identity.domain.AntiBotChallenge;
import fr.ephemere.identity.domain.AntiBotProof;
import fr.ephemere.identity.domain.SolvedChallenge;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

class AltchaChallengesTests {

    private static final String SECRET = "test-only-anti-bot-challenge-secret-0123456789";
    private static final Instant EXPIRES_AT = Instant.now().plus(20, ChronoUnit.MINUTES).truncatedTo(ChronoUnit.SECONDS);

    private final AltchaChallenges challenges = new AltchaChallenges(new AntiBotProperties(SECRET), JsonMapper.builder().build());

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

    private static AntiBotProof proof(String value) {
        return AntiBotProof.of(value).orElseThrow();
    }
}
