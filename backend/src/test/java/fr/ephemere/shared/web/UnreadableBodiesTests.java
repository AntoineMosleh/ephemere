package fr.ephemere.shared.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.mock.http.MockHttpInputMessage;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;

/** An unreadable request body becomes VALIDATION_FAILED, naming the field and never the value (ticket #99). */
class UnreadableBodiesTests {

    private static final JsonMapper STRICT = JsonMapper.builder()
            .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .build();

    enum Colour { RED, GREEN }

    record Item(String name, int quantity) {
    }

    record Form(LocalDate birthDate, Colour colour, List<Item> items) {
    }

    @Test
    void should_name_a_malformed_date_without_its_value() {
        ProblemDetail problem = problemFor("{\"birthDate\":\"12/04/1998\"}");

        assertThat(problem.getStatus()).isEqualTo(400);
        assertThat(problem.getProperties()).containsEntry("code", "VALIDATION_FAILED");
        assertThat(fields(problem)).containsExactly("birthDate");
        assertThat(problem.toString()).doesNotContain("12/04/1998");
    }

    @Test
    void should_name_a_value_out_of_the_list_without_it() {
        ProblemDetail problem = problemFor("{\"colour\":\"PURPLE-SECRET\"}");

        assertThat(fields(problem)).containsExactly("colour");
        assertThat(problem.toString()).doesNotContain("PURPLE-SECRET");
    }

    @Test
    void should_give_the_path_of_a_nested_field() {
        ProblemDetail problem = problemFor("{\"items\":[{\"name\":\"a\",\"quantity\":\"many-secret\"}]}");

        assertThat(fields(problem)).containsExactly("items[0].quantity");
        assertThat(problem.toString()).doesNotContain("many-secret");
    }

    @Test
    void should_name_an_unknown_field_without_its_value() {
        ProblemDetail problem = problemFor("{\"role\":\"admin-secret\"}");

        assertThat(fields(problem)).containsExactly("role");
        assertThat(problem.toString()).doesNotContain("admin-secret");
    }

    @Test
    void should_name_the_field_where_json_breaks_off_without_its_value() {
        ProblemDetail problem = problemFor("{\"birthDate\": \"secret-start");

        assertThat(fields(problem)).containsExactly("birthDate");
        assertThat(problem.toString()).doesNotContain("secret-start");
    }

    @Test
    void should_name_no_field_for_a_body_that_is_not_json() {
        ProblemDetail problem = problemFor("secret-start{");

        assertThat(problem.getProperties()).containsEntry("code", "VALIDATION_FAILED").doesNotContainKey("violations");
        assertThat(problem.toString()).doesNotContain("secret-start");
    }

    @Test
    void should_never_carry_a_detail_from_the_parser() {
        ProblemDetail problem = problemFor("{\"birthDate\":\"12/04/1998\"}");

        assertThat(problem.getDetail()).isNull();
    }

    private static ProblemDetail problemFor(String json) {
        JacksonException cause = catchThrowableOfType(JacksonException.class, () -> STRICT.readValue(json, Form.class));
        HttpMessageNotReadableException exception = new HttpMessageNotReadableException(
                "JSON parse error: " + cause.getMessage(), cause, new MockHttpInputMessage(json.getBytes()));
        return UnreadableBodies.problem(exception);
    }

    @SuppressWarnings("unchecked")
    private static List<String> fields(ProblemDetail problem) {
        List<Object> violations = (List<Object>) problem.getProperties().get("violations");
        return violations.stream()
                .map(violation -> violation instanceof Map<?, ?> map ? (String) map.get("field")
                        : ((fr.ephemere.shared.api.model.ViolationDto) violation).getField())
                .toList();
    }
}
