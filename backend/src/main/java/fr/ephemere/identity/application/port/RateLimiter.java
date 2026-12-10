package fr.ephemere.identity.application.port;

import java.time.Duration;

/** Counts requests per key in a fixed time window (ADR 0015). */
public interface RateLimiter {

    /** Counts this request and tells whether it stays within {@code maxRequests} per {@code window}. */
    RateLimitDecision tryAcquire(String key, int maxRequests, Duration window);

    sealed interface RateLimitDecision {

        record Allowed() implements RateLimitDecision {
        }

        record Refused(Duration retryAfter) implements RateLimitDecision {
        }
    }
}
