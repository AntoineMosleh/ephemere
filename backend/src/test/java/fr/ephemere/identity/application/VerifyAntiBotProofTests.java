package fr.ephemere.identity.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import fr.ephemere.identity.antibot.AntiBotChallengeFailedException;
import fr.ephemere.identity.application.port.AntiBotChallenges;
import fr.ephemere.identity.application.port.SolvedChallengeRegistry;
import fr.ephemere.identity.domain.AntiBotChallenge;
import fr.ephemere.identity.domain.AntiBotProof;
import fr.ephemere.identity.domain.SolvedChallenge;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;

class VerifyAntiBotProofTests {

    private static final Instant NOW = Instant.parse("2026-12-11T19:00:00Z");
    private static final String PROOF = "c29sdmVk";
    private static final SolvedChallenge SOLVED = new SolvedChallenge("signature-1", NOW.plus(Duration.ofMinutes(12)));

    private final ScriptedChallenges challenges = new ScriptedChallenges();
    private final InMemorySolvedChallengeRegistry registry = new InMemorySolvedChallengeRegistry();
    private final VerifyAntiBotProof verifyAntiBotProof =
            new VerifyAntiBotProof(challenges, registry, Clock.fixed(NOW, ZoneOffset.UTC));

    @Test
    void should_accept_a_solved_challenge_the_first_time() {
        challenges.solve(PROOF, SOLVED);

        assertThatNoException().isThrownBy(() -> verifyAntiBotProof.verify(PROOF));
    }

    @Test
    void should_register_the_solved_challenge_until_it_expires() {
        challenges.solve(PROOF, SOLVED);

        verifyAntiBotProof.verify(PROOF);

        assertThat(registry.marks).containsExactly(new Mark("signature-1", Duration.ofMinutes(12)));
    }

    @Test
    void should_refuse_the_same_solved_challenge_a_second_time() {
        challenges.solve(PROOF, SOLVED);
        verifyAntiBotProof.verify(PROOF);

        assertThatThrownBy(() -> verifyAntiBotProof.verify(PROOF)).isInstanceOf(AntiBotChallengeFailedException.class);
    }

    @Test
    void should_refuse_a_proof_that_the_challenges_do_not_verify() {
        assertThatThrownBy(() -> verifyAntiBotProof.verify(PROOF)).isInstanceOf(AntiBotChallengeFailedException.class);
        assertThat(registry.marks).isEmpty();
    }

    @Test
    void should_refuse_a_challenge_that_expired_by_the_server_clock() {
        challenges.solve(PROOF, new SolvedChallenge("signature-2", NOW));

        assertThatThrownBy(() -> verifyAntiBotProof.verify(PROOF)).isInstanceOf(AntiBotChallengeFailedException.class);
        assertThat(registry.marks).isEmpty();
    }

    @Test
    void should_refuse_a_missing_or_malformed_proof_without_verifying_it() {
        assertThatThrownBy(() -> verifyAntiBotProof.verify(null)).isInstanceOf(AntiBotChallengeFailedException.class);
        assertThatThrownBy(() -> verifyAntiBotProof.verify("A".repeat(4097)))
                .isInstanceOf(AntiBotChallengeFailedException.class);
        assertThat(challenges.verified).isEmpty();
    }

    @Test
    void should_never_tell_which_check_failed() {
        assertThatThrownBy(() -> verifyAntiBotProof.verify(null))
                .hasMessage(new AntiBotChallengeFailedException().getMessage());
        assertThatThrownBy(() -> verifyAntiBotProof.verify(PROOF))
                .hasMessage(new AntiBotChallengeFailedException().getMessage());
    }

    private record Mark(String signature, Duration timeToLive) {
    }

    private static final class ScriptedChallenges implements AntiBotChallenges {
        private final List<AntiBotProof> verified = new ArrayList<>();
        private String solvedProof;
        private SolvedChallenge solved;

        void solve(String proof, SolvedChallenge challenge) {
            solvedProof = proof;
            solved = challenge;
        }

        @Override
        public AntiBotChallenge issue(Instant expiresAt) {
            throw new UnsupportedOperationException("not used when verifying");
        }

        @Override
        public Optional<SolvedChallenge> verify(AntiBotProof proof) {
            verified.add(proof);
            return proof.value().equals(solvedProof) ? Optional.of(solved) : Optional.empty();
        }
    }

    private static final class InMemorySolvedChallengeRegistry implements SolvedChallengeRegistry {
        private final Set<String> used = new HashSet<>();
        private final List<Mark> marks = new ArrayList<>();

        @Override
        public boolean markUsed(SolvedChallenge challenge, Duration timeToLive) {
            if (!used.add(challenge.signature())) {
                return false;
            }
            marks.add(new Mark(challenge.signature(), timeToLive));
            return true;
        }
    }
}
