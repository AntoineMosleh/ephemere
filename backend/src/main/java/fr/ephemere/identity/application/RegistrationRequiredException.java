package fr.ephemere.identity.application;

/** The signed-in person has not completed the first sign-in yet: no profile to read or change. */
public class RegistrationRequiredException extends RuntimeException {

    public RegistrationRequiredException() {
        super("First sign-in not completed");
    }
}
