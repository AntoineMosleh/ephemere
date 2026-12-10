package fr.ephemere.identity.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import fr.ephemere.identity.domain.EmailAddress;
import fr.ephemere.identity.domain.MagicLinkToken;
import fr.ephemere.identity.domain.PendingMagicLink;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class UseMagicLinkTests {

    private static final EmailAddress ADDRESS = new EmailAddress("personne@example.org");
    private static final Instant ISSUED_AT = Instant.parse("2026-12-10T20:00:00Z");
    private static final MagicLinkToken TOKEN = new MagicLinkToken("test-only-token");

    private final InMemoryMagicLinkStore store = new InMemoryMagicLinkStore();

    @Test
    void should_tell_who_the_link_belongs_to_when_used_once() {
        issueLink();

        assertThat(useAt(ISSUED_AT.plusSeconds(60)).use(TOKEN)).isEqualTo(ADDRESS);
    }

    @Test
    void should_refuse_a_link_already_used() {
        issueLink();
        UseMagicLink useMagicLink = useAt(ISSUED_AT.plusSeconds(60));
        useMagicLink.use(TOKEN);

        assertThatThrownBy(() -> useMagicLink.use(TOKEN)).isInstanceOf(InvalidMagicLinkException.class);
    }

    @Test
    void should_refuse_an_unknown_link() {
        assertThatThrownBy(() -> useAt(ISSUED_AT).use(TOKEN)).isInstanceOf(InvalidMagicLinkException.class);
    }

    @Test
    void should_accept_a_link_just_before_15_minutes() {
        issueLink();

        assertThat(useAt(ISSUED_AT.plus(Duration.ofMinutes(15)).minusMillis(1)).use(TOKEN)).isEqualTo(ADDRESS);
    }

    @Test
    void should_refuse_a_link_older_than_15_minutes() {
        issueLink();

        assertThatThrownBy(() -> useAt(ISSUED_AT.plus(Duration.ofMinutes(15))).use(TOKEN))
                .isInstanceOf(InvalidMagicLinkException.class);
    }

    @Test
    void should_never_reveal_the_token_in_the_refusal() {
        assertThatThrownBy(() -> useAt(ISSUED_AT).use(TOKEN)).hasMessageNotContaining(TOKEN.value());
    }

    private void issueLink() {
        store.save(TOKEN.hash(), new PendingMagicLink(ADDRESS, ISSUED_AT.plus(Duration.ofMinutes(15))), Duration.ofMinutes(15));
    }

    private UseMagicLink useAt(Instant now) {
        return new UseMagicLink(store, Clock.fixed(now, ZoneOffset.UTC));
    }
}
