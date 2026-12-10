package fr.ephemere.identity.domain;

/** SHA-256 hash of a magic link token, in lowercase hexadecimal: what is stored instead of the token. */
public record MagicLinkTokenHash(String value) {
}
