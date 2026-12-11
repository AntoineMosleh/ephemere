package fr.ephemere.identity.domain;

/** The declared birth date gives less than 18 years (P7). The date itself is never in the message. */
public class UnderageException extends RuntimeException {

    public UnderageException() {
        super("Registration refused: under 18");
    }
}
