package fr.ephemere.identity.infrastructure;

/** Checks a secret setting at startup: a missing or short secret stops the application rather than weakening it. */
final class SecretSetting {

    static final int MIN_LENGTH = 32;

    private SecretSetting() {
    }

    static String require(String secret, String name) {
        if (secret == null || secret.isBlank() || secret.length() < MIN_LENGTH) {
            throw new IllegalArgumentException(
                    name + " must be a random secret of at least " + MIN_LENGTH + " characters (see .env.example)");
        }
        return secret;
    }
}
