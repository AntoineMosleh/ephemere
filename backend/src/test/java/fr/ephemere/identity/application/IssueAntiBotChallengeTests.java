package fr.ephemere.identity.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import fr.ephemere.identity.application.port.AntiBotChallenges;
import fr.ephemere.identity.application.port.RateLimiter;
import fr.ephemere.identity.domain.AntiBotChallenge;
import fr.ephemere.identity.domain.AntiBotProof;
import fr.ephemere.identity.domain.SolvedChallenge;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class IssueAntiBotChallengeTests {

    private static final Instant NOW = Instant.parse("2026-12-11T19:00:00Z");
    private static final String CLIENT = "203.0.113.7";

    private final RecordingChallenges challenges = new RecordingChallenges();
    private final ScriptedRateLimiter rateLimiter = new ScriptedRateLimiter();
    private final IssueAntiBotChallenge issueAntiBotChallenge =
            new IssueAntiBotChallenge(rateLimiter, challenges, Clock.fixed(NOW, ZoneOffset.UTC));

    @Test
    void should_issue_a_challenge_that_expires_in_20_minutes() {
        AntiBotChallenge challenge = issueAntiBotChallenge.issue(CLIENT);

        assertThat(challenge.expiresAt()).isEqualTo(Instant.parse("2026-12-11T19:20:00Z"));
        assertThat(challenges.requestedExpiries).containsExactly(Instant.parse("2026-12-11T19:20:00Z"));
    }

    @Test
    void should_count_requests_per_client_thirty_per_minute() {
        issueAntiBotChallenge.issue(CLIENT);

        assertThat(rateLimiter.calls).containsExactly(new RateLimitCall("anti-bot-challenge:" + CLIENT, 30, Duration.ofMinutes(1)));
    }

    @Test
    void should_issue_nothing_when_the_rate_limit_is_reached() {
        rateLimiter.refuseWith(Duration.ofSeconds(17));

        assertThatThrownBy(() -> issueAntiBotChallenge.issue(CLIENT))
                .isInstanceOfSatisfying(TooManyAntiBotChallengeRequestsException.class,
                        exception -> assertThat(exception.retryAfter()).isEqualTo(Duration.ofSeconds(17)));
        assertThat(challenges.requestedExpiries).isEmpty();
    }

    private record RateLimitCall(String key, int maxRequests, Duration window) {
    }

    private static final class RecordingChallenges implements AntiBotChallenges {
        private final List<Instant> requestedExpiries = new ArrayList<>();

        @Override
        public AntiBotChallenge issue(Instant expiresAt) {
            requestedExpiries.add(expiresAt);
            return new AntiBotChallenge(Map.of("signature", "s"), expiresAt);
        }

        @Override
        public Optional<SolvedChallenge> verify(AntiBotProof proof) {
            throw new UnsupportedOperationException("not used when issuing");
        }
    }

    private static final class ScriptedRateLimiter implements RateLimiter {
        private final List<RateLimitCall> calls = new ArrayList<>();
        private RateLimitDecision decision = new RateLimitDecision.Allowed();

        void refuseWith(Duration retryAfter) {
            decision = new RateLimitDecision.Refused(retryAfter);
        }

        @Override
        public RateLimitDecision tryAcquire(String key, int maxRequests, Duration window) {
            calls.add(new RateLimitCall(key, maxRequests, window));
            return decision;
        }
    }
}
