package fr.ephemere.identity.web;

import fr.ephemere.identity.antibot.AntiBotChallengeFailedException;
import fr.ephemere.identity.application.AlreadyRegisteredException;
import fr.ephemere.identity.application.InvalidMagicLinkException;
import fr.ephemere.identity.application.RegistrationRequiredException;
import fr.ephemere.identity.application.TooManyAntiBotChallengeRequestsException;
import fr.ephemere.identity.application.TooManyMagicLinkRequestsException;
import fr.ephemere.identity.domain.InvalidEmailAddressException;
import fr.ephemere.identity.domain.InvalidFormException;
import fr.ephemere.identity.domain.UnderageException;
import fr.ephemere.shared.api.model.ProblemCodeDto;
import fr.ephemere.shared.api.model.ViolationCodeDto;
import fr.ephemere.shared.api.model.ViolationDto;
import java.time.Duration;
import java.util.List;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Turns identity errors into the Problem Details of the contract. Never echoes a value sent by the person.
 * Runs before the generic handler of shared, whose catch-all would otherwise answer 500.
 */
@RestControllerAdvice(assignableTypes = {IdentityController.class, AntiBotController.class})
@Order(Ordered.HIGHEST_PRECEDENCE)
class IdentityExceptionHandler {

    private static final String EMAIL_FIELD = "email";
    private static final String TOKEN_FIELD = "token";

    @ExceptionHandler(InvalidEmailAddressException.class)
    ProblemDetail handleInvalidEmailAddress(InvalidEmailAddressException exception) {
        ProblemDetail problem = problem(HttpStatus.BAD_REQUEST, ProblemCodeDto.VALIDATION_FAILED);
        problem.setProperty("violations", List.of(new ViolationDto(EMAIL_FIELD, violationCode(exception.reason()))));
        return problem;
    }

    @ExceptionHandler(MissingSessionTokenException.class)
    ProblemDetail handleMissingSessionToken() {
        ProblemDetail problem = problem(HttpStatus.BAD_REQUEST, ProblemCodeDto.VALIDATION_FAILED);
        problem.setProperty("violations", List.of(new ViolationDto(TOKEN_FIELD, ViolationCodeDto.REQUIRED)));
        return problem;
    }

    @ExceptionHandler(InvalidMagicLinkException.class)
    ProblemDetail handleInvalidMagicLink() {
        return problem(HttpStatus.UNAUTHORIZED, ProblemCodeDto.MAGIC_LINK_INVALID);
    }

    @ExceptionHandler(InvalidFormException.class)
    ProblemDetail handleInvalidRegistration(InvalidFormException exception) {
        ProblemDetail problem = problem(HttpStatus.BAD_REQUEST, ProblemCodeDto.VALIDATION_FAILED);
        problem.setProperty("violations", exception.violations().stream()
                .map(violation -> new ViolationDto(violation.field(), violationCode(violation.reason())))
                .toList());
        return problem;
    }

    @ExceptionHandler(UnderageException.class)
    ProblemDetail handleUnderage() {
        return problem(HttpStatus.UNPROCESSABLE_CONTENT, ProblemCodeDto.UNDERAGE);
    }

    @ExceptionHandler(RegistrationRequiredException.class)
    ProblemDetail handleRegistrationRequired() {
        return problem(HttpStatus.FORBIDDEN, ProblemCodeDto.REGISTRATION_REQUIRED);
    }

    @ExceptionHandler(AlreadyRegisteredException.class)
    ProblemDetail handleAlreadyRegistered() {
        return problem(HttpStatus.CONFLICT, ProblemCodeDto.ALREADY_REGISTERED);
    }

    @ExceptionHandler(AntiBotChallengeFailedException.class)
    ProblemDetail handleAntiBotChallengeFailed() {
        return problem(HttpStatus.FORBIDDEN, ProblemCodeDto.ANTI_BOT_CHALLENGE_FAILED);
    }

    @ExceptionHandler(TooManyMagicLinkRequestsException.class)
    ResponseEntity<ProblemDetail> handleTooManyRequests(TooManyMagicLinkRequestsException exception) {
        return tooManyRequests(exception.retryAfter());
    }

    @ExceptionHandler(TooManyAntiBotChallengeRequestsException.class)
    ResponseEntity<ProblemDetail> handleTooManyChallengeRequests(TooManyAntiBotChallengeRequestsException exception) {
        return tooManyRequests(exception.retryAfter());
    }

    private static ResponseEntity<ProblemDetail> tooManyRequests(Duration retryAfter) {
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .header(HttpHeaders.RETRY_AFTER, String.valueOf(retryAfter.toSeconds()))
                .body(problem(HttpStatus.TOO_MANY_REQUESTS, ProblemCodeDto.RATE_LIMITED));
    }

    private static ProblemDetail problem(HttpStatus status, ProblemCodeDto code) {
        ProblemDetail problem = ProblemDetail.forStatus(status);
        problem.setProperty("code", code.getValue());
        return problem;
    }

    private static ViolationCodeDto violationCode(InvalidEmailAddressException.Reason reason) {
        return switch (reason) {
            case MISSING -> ViolationCodeDto.REQUIRED;
            case TOO_LONG -> ViolationCodeDto.TOO_LONG;
            case MALFORMED -> ViolationCodeDto.INVALID_FORMAT;
        };
    }

    private static ViolationCodeDto violationCode(InvalidFormException.Reason reason) {
        return switch (reason) {
            case REQUIRED -> ViolationCodeDto.REQUIRED;
            case INVALID_FORMAT -> ViolationCodeDto.INVALID_FORMAT;
            case MUST_BE_TRUE -> ViolationCodeDto.MUST_BE_TRUE;
        };
    }
}
