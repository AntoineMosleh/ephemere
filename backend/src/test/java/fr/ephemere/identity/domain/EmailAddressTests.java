package fr.ephemere.identity.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class EmailAddressTests {

    @Test
    void should_keep_a_valid_address() {
        assertThat(new EmailAddress("personne@example.org").value()).isEqualTo("personne@example.org");
    }

    @Test
    void should_normalize_case_and_surrounding_spaces_so_that_one_mailbox_has_one_address() {
        assertThat(new EmailAddress("  Personne@Example.ORG ")).isEqualTo(new EmailAddress("personne@example.org"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void should_refuse_a_missing_address(String missing) {
        assertRefused(missing, InvalidEmailAddressException.Reason.MISSING);
    }

    @Test
    void should_refuse_an_address_longer_than_254_characters() {
        String tooLong = "a".repeat(243) + "@example.org"; // 243 + 12 = 255 characters

        assertRefused(tooLong, InvalidEmailAddressException.Reason.TOO_LONG);
    }

    @Test
    void should_accept_an_address_of_exactly_254_characters() {
        String longest = "a".repeat(242) + "@example.org"; // 242 + 12 = 254 characters

        assertThat(new EmailAddress(longest).value()).hasSize(254);
    }

    @ParameterizedTest
    @ValueSource(strings = {"personne", "personne@", "@example.org", "personne@example", "per sonne@example.org",
            "personne@@example.org", "personne@exa mple.org"})
    void should_refuse_a_malformed_address(String malformed) {
        assertRefused(malformed, InvalidEmailAddressException.Reason.MALFORMED);
    }

    @Test
    void should_never_reveal_the_refused_address_in_the_exception() {
        assertThatThrownBy(() -> new EmailAddress("secret-person"))
                .hasMessageNotContaining("secret-person");
    }

    @Test
    void should_never_reveal_the_address_when_printed() {
        assertThat(new EmailAddress("personne@example.org").toString()).doesNotContain("personne");
    }

    private static void assertRefused(String value, InvalidEmailAddressException.Reason expected) {
        assertThatThrownBy(() -> new EmailAddress(value))
                .isInstanceOfSatisfying(InvalidEmailAddressException.class,
                        exception -> assertThat(exception.reason()).isEqualTo(expected));
    }
}
