package fr.ephemere.identity.domain;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;

/**
 * The secret sent in a magic link (ADR 0015): long, random, single use. Only its hash is stored.
 * It is never printed, so that it cannot end up in a log by accident.
 */
public record MagicLinkToken(String value) {

    private static final int RANDOM_BYTES = 32;
    private static final SecureRandom RANDOM = new SecureRandom();

    public static MagicLinkToken generate() {
        byte[] bytes = new byte[RANDOM_BYTES];
        RANDOM.nextBytes(bytes);
        return new MagicLinkToken(Base64.getUrlEncoder().withoutPadding().encodeToString(bytes));
    }

    /** A fast hash is enough: the token is random over 256 bits, so it cannot be guessed. */
    public MagicLinkTokenHash hash() {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.US_ASCII));
            return new MagicLinkTokenHash(HexFormat.of().formatHex(digest));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("Every Java platform provides SHA-256", exception);
        }
    }

    @Override
    public String toString() {
        return "MagicLinkToken[redacted]";
    }
}
