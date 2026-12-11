package fr.ephemere.identity.application;

import fr.ephemere.identity.application.port.RateLimiter;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/** Records each rate limit call and answers what the test scripted: allowed, unless told to refuse. */
final class ScriptedRateLimiter implements RateLimiter {

    record Call(String key, int maxRequests, Duration window) {
    }

    final List<Call> calls = new ArrayList<>();
    private RateLimitDecision decision = new RateLimitDecision.Allowed();

    void refuseWith(Duration retryAfter) {
        decision = new RateLimitDecision.Refused(retryAfter);
    }

    @Override
    public RateLimitDecision tryAcquire(String key, int maxRequests, Duration window) {
        calls.add(new Call(key, maxRequests, window));
        return decision;
    }
}
