package fr.ephemere.identity.application;

/** Unknown, already used or expired: one single error, so that the answer reveals nothing (contract). */
public class InvalidMagicLinkException extends RuntimeException {

    public InvalidMagicLinkException() {
        super("Unknown, already used or expired magic link");
    }
}
