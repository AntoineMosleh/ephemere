package fr.ephemere.identity.domain;

/** The message names the reason only: never the refused address. */
public class InvalidEmailAddressException extends RuntimeException {

    public enum Reason { MISSING, TOO_LONG, MALFORMED }

    private final Reason reason;

    public InvalidEmailAddressException(Reason reason) {
        super("Invalid e-mail address: " + reason);
        this.reason = reason;
    }

    public Reason reason() {
        return reason;
    }
}
