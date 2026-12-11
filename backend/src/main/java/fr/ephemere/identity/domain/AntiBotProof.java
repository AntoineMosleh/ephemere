package fr.ephemere.identity.domain;

import java.util.Optional;
import java.util.regex.Pattern;

/** The proof sent by the anti-bot widget: Base64 text, opaque until it is verified. Always well formed. */
public record AntiBotProof(String value) {

    private static final Pattern BASE64 = Pattern.compile("[A-Za-z0-9+/]+={0,2}");

    public AntiBotProof {
        if (!isWellFormed(value)) {
            // The value comes from the client: never put it in the message.
            throw new IllegalArgumentException("Malformed anti-bot proof");
        }
    }

    /** Returns a proof only if it is well formed. */
    public static Optional<AntiBotProof> of(String raw) {
        return isWellFormed(raw) ? Optional.of(new AntiBotProof(raw)) : Optional.empty();
    }

    /** The length is checked first, before reading the content. */
    private static boolean isWellFormed(String raw) {
        return raw != null && raw.length() <= AntiBotPolicy.MAX_PROOF_LENGTH && BASE64.matcher(raw).matches();
    }
}
