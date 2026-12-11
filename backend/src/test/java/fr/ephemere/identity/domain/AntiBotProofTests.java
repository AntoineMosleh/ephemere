package fr.ephemere.identity.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class AntiBotProofTests {

    @Test
    void should_accept_a_base64_proof_of_at_most_4096_characters() {
        String longest = "A".repeat(4092) + "AA==";

        assertThat(AntiBotProof.of("eyJjaGFsbGVuZ2UiOnt9fQ==")).isPresent();
        assertThat(AntiBotProof.of(longest)).map(AntiBotProof::value).contains(longest);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "not base64!", "abc=def", "ab==="})
    void should_refuse_a_missing_or_malformed_proof(String raw) {
        assertThat(AntiBotProof.of(raw)).isEmpty();
    }

    @Test
    void should_refuse_a_proof_longer_than_4096_characters_without_reading_it_further() {
        assertThat(AntiBotProof.of("A".repeat(4097))).isEmpty();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"not base64!"})
    void should_never_build_a_malformed_proof_directly(String raw) {
        assertThatIllegalArgumentException().isThrownBy(() -> new AntiBotProof(raw));
        assertThatIllegalArgumentException().isThrownBy(() -> new AntiBotProof("A".repeat(4097)));
    }
}
