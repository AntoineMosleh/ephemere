package fr.ephemere.identity.domain;

import java.util.List;

/** A form (first sign-in, profile update) with missing or wrong fields. Names the fields, never their values. */
public class InvalidFormException extends RuntimeException {

    public enum Reason { REQUIRED, INVALID_FORMAT, MUST_BE_TRUE }

    public record Violation(String field, Reason reason) {
    }

    private final List<Violation> violations;

    public InvalidFormException(List<Violation> violations) {
        super("Invalid form: " + violations);
        this.violations = List.copyOf(violations);
    }

    public List<Violation> violations() {
        return violations;
    }
}
