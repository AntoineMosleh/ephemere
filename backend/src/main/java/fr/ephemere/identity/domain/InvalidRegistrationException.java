package fr.ephemere.identity.domain;

import java.util.List;

/** A first sign-in form with missing or wrong fields. Names the fields, never their values. */
public class InvalidRegistrationException extends RuntimeException {

    public enum Reason { REQUIRED, INVALID_FORMAT, MUST_BE_TRUE }

    public record Violation(String field, Reason reason) {
    }

    private final List<Violation> violations;

    public InvalidRegistrationException(List<Violation> violations) {
        super("Invalid registration: " + violations);
        this.violations = List.copyOf(violations);
    }

    public List<Violation> violations() {
        return violations;
    }
}
