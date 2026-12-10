package fr.ephemere.identity.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import fr.ephemere.identity.application.port.MagicLinkSender;
import fr.ephemere.identity.application.port.MagicLinkStore;
import fr.ephemere.identity.application.port.RateLimiter;
import fr.ephemere.identity.domain.EmailAddress;
import fr.ephemere.identity.domain.MagicLinkToken;
import fr.ephemere.identity.domain.MagicLinkTokenHash;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class RequestMagicLinkTests {

    private static final EmailAddress ADDRESS = new EmailAddress("personne@example.org");

    private final InMemoryMagicLinkStore store = new InMemoryMagicLinkStore();
    private final RecordingMagicLinkSender sender = new RecordingMagicLinkSender();
    private final ScriptedRateLimiter rateLimiter = new ScriptedRateLimiter();
    private final RequestMagicLink requestMagicLink = new RequestMagicLink(rateLimiter, store, sender);

    @Test
    void should_send_a_magic_link_to_the_requested_address() {
        requestMagicLink.request(ADDRESS);

        assertThat(sender.sent).extracting(SentLink::to).containsExactly(ADDRESS);
    }

    @Test
    void should_store_only_the_hash_of_the_sent_token_with_the_address() {
        requestMagicLink.request(ADDRESS);

        MagicLinkToken sentToken = sender.sent.getFirst().token();
        assertThat(store.saved).containsExactly(new SavedLink(sentToken.hash(), ADDRESS, Duration.ofMinutes(15)));
    }

    @Test
    void should_send_a_new_token_for_each_request() {
        requestMagicLink.request(ADDRESS);
        requestMagicLink.request(ADDRESS);

        assertThat(sender.sent.get(0).token()).isNotEqualTo(sender.sent.get(1).token());
    }

    @Test
    void should_count_requests_per_address_three_per_15_minutes() {
        requestMagicLink.request(ADDRESS);
        requestMagicLink.request(new EmailAddress("autre@example.org"));

        assertThat(rateLimiter.calls).containsExactly(
                new RateLimitCall("magic-link:personne@example.org", 3, Duration.ofMinutes(15)),
                new RateLimitCall("magic-link:autre@example.org", 3, Duration.ofMinutes(15)));
    }

    @Test
    void should_neither_store_nor_send_when_the_rate_limit_is_reached() {
        rateLimiter.refuseWith(Duration.ofSeconds(42));

        assertThatThrownBy(() -> requestMagicLink.request(ADDRESS))
                .isInstanceOfSatisfying(TooManyMagicLinkRequestsException.class,
                        exception -> assertThat(exception.retryAfter()).isEqualTo(Duration.ofSeconds(42)));
        assertThat(store.saved).isEmpty();
        assertThat(sender.sent).isEmpty();
    }

    private record SavedLink(MagicLinkTokenHash hash, EmailAddress address, Duration validity) {
    }

    private record SentLink(EmailAddress to, MagicLinkToken token) {
    }

    private record RateLimitCall(String key, int maxRequests, Duration window) {
    }

    private static final class InMemoryMagicLinkStore implements MagicLinkStore {
        private final List<SavedLink> saved = new ArrayList<>();

        @Override
        public void save(MagicLinkTokenHash hash, EmailAddress address, Duration validity) {
            saved.add(new SavedLink(hash, address, validity));
        }
    }

    private static final class RecordingMagicLinkSender implements MagicLinkSender {
        private final List<SentLink> sent = new ArrayList<>();

        @Override
        public void send(EmailAddress to, MagicLinkToken token) {
            sent.add(new SentLink(to, token));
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
