package fr.ephemere.identity.domain;

import java.util.Optional;
import java.util.regex.Pattern;

/** The proof sent by the anti-bot widget: Base64 text, opaque until it is verified. */
public record AntiBotProof(String value) {

    private static final Pattern BASE64 = Pattern.compile("[A-Za-z0-9+/]+={0,2}");

    /** Returns a proof only if it is well formed; the length is checked first, before reading the content. */
    public static Optional<AntiBotProof> of(String raw) {
        if (raw == null || raw.length() > AntiBotPolicy.MAX_PROOF_LENGTH || !BASE64.matcher(raw).matches()) {
            return Optional.empty();
        }
        return Optional.of(new AntiBotProof(raw));
    }
}
