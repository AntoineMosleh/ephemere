package fr.ephemere.shared.web;

import fr.ephemere.shared.api.model.ProblemCodeDto;
import fr.ephemere.shared.api.model.ViolationCodeDto;
import fr.ephemere.shared.api.model.ViolationDto;
import java.util.List;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import tools.jackson.core.JacksonException;

/**
 * Turns an unreadable request body (broken JSON, malformed date, value out of a list, unknown field)
 * into the VALIDATION_FAILED problem of the contract (ticket #99).
 * Only the path of the field is kept: the parser's message often quotes the value sent, so it is never used.
 */
final class UnreadableBodies {

    private UnreadableBodies() {
    }

    static ProblemDetail problem(HttpMessageNotReadableException exception) {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        problem.setProperty("code", ProblemCodeDto.VALIDATION_FAILED.getValue());
        fieldPath(exception).ifPresent(field ->
                problem.setProperty("violations", List.of(new ViolationDto(field, ViolationCodeDto.INVALID_FORMAT))));
        return problem;
    }

    /** Such as {@code birthDate} or {@code items[0].quantity}; empty when the JSON itself is broken. */
    private static Optional<String> fieldPath(HttpMessageNotReadableException exception) {
        if (!(exception.getCause() instanceof JacksonException cause) || cause.getPath().isEmpty()) {
            return Optional.empty();
        }
        StringBuilder path = new StringBuilder();
        for (JacksonException.Reference reference : cause.getPath()) {
            if (reference.getPropertyName() != null) {
                path.append(path.isEmpty() ? "" : ".").append(reference.getPropertyName());
            } else if (reference.getIndex() >= 0) {
                path.append('[').append(reference.getIndex()).append(']');
            }
        }
        return path.isEmpty() ? Optional.empty() : Optional.of(path.toString());
    }
}
