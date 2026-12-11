package fr.ephemere.identity.antibot;

/** Checks the anti-bot proof sent with a registration or a call creation. */
public interface AntiBotVerification {

    /**
     * Accepts a proof once: a missing, malformed, expired, invalid or reused proof throws, always the same way.
     *
     * @throws AntiBotChallengeFailedException whatever the reason
     */
    void verify(String proof);
}
