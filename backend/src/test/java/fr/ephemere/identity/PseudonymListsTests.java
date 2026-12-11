package fr.ephemere.identity;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Locale;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

/**
 * Word lists of the random pseudonyms (P13, ticket #56): an animal or a well-known character, then an adjective.
 * The words themselves are chosen and reviewed by a human; this test only guards their form.
 */
class PseudonymListsTests {

    private static final String FOLDER = "/identity/pseudonyms/";
    /** Letters (accents included), spaces, hyphens and apostrophes: nothing that could break a display. */
    private static final String WORD = "[\\p{L}][\\p{L} '-]*[\\p{L}]";
    private static final int MAX_LENGTH = 30;

    @ParameterizedTest
    @ValueSource(strings = {"animals.json", "characters.json", "adjectives.json"})
    void should_be_a_non_empty_list_without_duplicate(String file) throws IOException {
        List<String> words = read(file);

        assertThat(words).isNotEmpty();
        assertThat(words.stream().map(word -> word.toLowerCase(Locale.ROOT))).doesNotHaveDuplicates();
    }

    @ParameterizedTest
    @ValueSource(strings = {"animals.json", "characters.json", "adjectives.json"})
    void should_hold_short_plain_words(String file) throws IOException {
        assertThat(read(file)).allSatisfy(word -> assertThat(word).matches(WORD).hasSizeLessThanOrEqualTo(MAX_LENGTH));
    }

    @ParameterizedTest
    @ValueSource(strings = {"animals.json", "characters.json"})
    void should_start_names_with_a_capital(String file) throws IOException {
        assertThat(read(file)).allSatisfy(name -> assertThat(Character.isUpperCase(name.codePointAt(0))).isTrue());
    }

    /** « Renard tranquille »: the adjective follows the name, in lower case. */
    @ParameterizedTest
    @ValueSource(strings = {"adjectives.json"})
    void should_write_adjectives_in_lower_case(String file) throws IOException {
        assertThat(read(file)).allSatisfy(adjective -> assertThat(adjective).isEqualTo(adjective.toLowerCase(Locale.ROOT)));
    }

    private static List<String> read(String file) throws IOException {
        try (InputStream content = PseudonymListsTests.class.getResourceAsStream(FOLDER + file)) {
            assertThat(content).as("list %s", file).isNotNull();
            return JsonMapper.shared().readValue(content, new TypeReference<>() { });
        }
    }
}
