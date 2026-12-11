package fr.ephemere.identity.application;

/** The first sign-in is already completed for this e-mail. */
public class AlreadyRegisteredException extends RuntimeException {

    public AlreadyRegisteredException() {
        super("First sign-in already completed");
    }
}
