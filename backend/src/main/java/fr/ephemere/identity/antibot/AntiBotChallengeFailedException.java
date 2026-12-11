package fr.ephemere.identity.antibot;

/** The anti-bot proof is refused. The message never tells why, so that a bot learns nothing from it. */
public class AntiBotChallengeFailedException extends RuntimeException {

    public AntiBotChallengeFailedException() {
        super("Anti-bot challenge failed");
    }
}
