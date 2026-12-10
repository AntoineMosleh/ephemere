package fr.ephemere.identity.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class MagicLinkTokenTests {

    /** 32 random bytes = 256 bits, written as 43 base64url characters without padding. */
    private static final String URL_SAFE_256_BITS = "^[A-Za-z0-9_-]{43}$";

    @Test
    void should_generate_a_long_url_safe_token() {
        assertThat(MagicLinkToken.generate().value()).matches(URL_SAFE_256_BITS);
    }

    @Test
    void should_generate_a_different_token_each_time() {
        Set<String> tokens = new HashSet<>();
        for (int i = 0; i < 1_000; i++) {
            tokens.add(MagicLinkToken.generate().value());
        }

        assertThat(tokens).hasSize(1_000);
    }

    @Test
    void should_hash_the_token_with_sha_256() {
        // Reference value of SHA-256("abc"), computed outside the code under test (sha256sum).
        assertThat(new MagicLinkToken("abc").hash())
                .isEqualTo(new MagicLinkTokenHash("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad"));
    }

    @Test
    void should_never_reveal_the_token_when_printed() {
        MagicLinkToken token = MagicLinkToken.generate();

        assertThat(token.toString()).doesNotContain(token.value());
    }
}
