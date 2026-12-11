package fr.ephemere.identity.infrastructure;

import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatNoException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

/** Without its secrets, the application refuses to start: the anti-bot check can never be switched off. */
class SecretPropertiesTests {

    private static final String LONG_ENOUGH = "a".repeat(32);

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "change-me", "thirty-one-characters-is-short"})
    void should_refuse_a_missing_or_short_anti_bot_challenge_secret(String secret) {
        assertThatIllegalArgumentException().isThrownBy(() -> new AntiBotProperties(secret));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "change-me", "thirty-one-characters-is-short"})
    void should_refuse_a_missing_or_short_rate_limit_key_secret(String secret) {
        assertThatIllegalArgumentException().isThrownBy(() -> new RateLimitProperties(secret));
    }

    @Test
    void should_accept_secrets_of_at_least_32_characters() {
        assertThatNoException().isThrownBy(() -> new AntiBotProperties(LONG_ENOUGH));
        assertThatNoException().isThrownBy(() -> new RateLimitProperties(LONG_ENOUGH));
    }

    @Test
    void should_never_show_a_secret_in_its_text_form() {
        org.assertj.core.api.Assertions.assertThat(new AntiBotProperties(LONG_ENOUGH).toString()).doesNotContain(LONG_ENOUGH);
        org.assertj.core.api.Assertions.assertThat(new RateLimitProperties(LONG_ENOUGH).toString()).doesNotContain(LONG_ENOUGH);
    }
}
