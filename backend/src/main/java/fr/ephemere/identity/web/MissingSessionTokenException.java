package fr.ephemere.identity.web;

/** POST /session without its token: a malformed request, not an invalid link. */
class MissingSessionTokenException extends RuntimeException {

    MissingSessionTokenException() {
        super("Session opening without token");
    }
}
