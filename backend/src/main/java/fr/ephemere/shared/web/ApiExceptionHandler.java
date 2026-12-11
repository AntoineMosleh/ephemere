package fr.ephemere.shared.web;

import fr.ephemere.shared.api.model.ProblemCodeDto;
import fr.ephemere.shared.api.model.ViolationCodeDto;
import fr.ephemere.shared.api.model.ViolationDto;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import tools.jackson.databind.exc.UnrecognizedPropertyException;

/**
 * Answers every error with Problem Details (RFC 9457), as promised by contracts/openapi.yaml.
 * Framework exceptions keep Spring's handling; any other failure becomes a generic 500
 * whose body reveals nothing of the implementation.
 */
@RestControllerAdvice
class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger LOG = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler(Exception.class)
    ProblemDetail handleUnexpectedFailure(Exception exception) {
        // Server-side only. Exception messages never carry message content (CLAUDE.md rule 1).
        LOG.error("Unexpected failure while handling a request", exception);
        return ProblemDetail.forStatus(HttpStatus.INTERNAL_SERVER_ERROR);
    }

    /**
     * A field the contract does not allow (additionalProperties: false) is named, never its value.
     * Other unreadable bodies keep Spring's answer until ticket #99.
     */
    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException exception,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        if (exception.getCause() instanceof UnrecognizedPropertyException unknownField) {
            ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
            problem.setProperty("code", ProblemCodeDto.VALIDATION_FAILED.getValue());
            problem.setProperty("violations",
                    List.of(new ViolationDto(unknownField.getPropertyName(), ViolationCodeDto.INVALID_FORMAT)));
            return ResponseEntity.badRequest().body(problem);
        }
        return super.handleHttpMessageNotReadable(exception, headers, status, request);
    }
}
