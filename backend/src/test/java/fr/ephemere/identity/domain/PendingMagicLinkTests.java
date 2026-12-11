package fr.ephemere.identity.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import org.junit.jupiter.api.Test;

class PendingMagicLinkTests {

    private static final Instant EXPIRES_AT = Instant.parse("2026-12-10T20:15:00Z");
    private final PendingMagicLink link = new PendingMagicLink(new EmailAddress("personne@example.org"), EXPIRES_AT);

    @Test
    void should_still_be_valid_one_millisecond_before_its_expiry() {
        assertThat(link.isExpiredAt(Instant.parse("2026-12-10T20:14:59.999Z"))).isFalse();
    }

    @Test
    void should_be_expired_at_its_expiry() {
        assertThat(link.isExpiredAt(EXPIRES_AT)).isTrue();
    }

    @Test
    void should_be_expired_after_its_expiry() {
        assertThat(link.isExpiredAt(Instant.parse("2026-12-10T21:00:00Z"))).isTrue();
    }

    @Test
    void should_start_valid_for_15_minutes_from_its_issue() {
        Instant issuedAt = Instant.parse("2026-12-10T20:00:00Z");

        PendingMagicLink issued = PendingMagicLink.issue(new EmailAddress("personne@example.org"), issuedAt);

        assertThat(issued.expiresAt()).isEqualTo(Instant.parse("2026-12-10T20:15:00Z"));
    }
}
