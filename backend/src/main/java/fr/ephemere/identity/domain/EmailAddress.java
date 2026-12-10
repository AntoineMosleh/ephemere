package fr.ephemere.identity.domain;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * An e-mail address, normalized so that one mailbox always gives the same address.
 * The format check stays deliberately loose: only sending the magic link proves that the mailbox exists.
 * It is never printed, so that it cannot end up in a log by accident.
 */
public record EmailAddress(String value) {

    /** RFC 5321 limit for a forward path. */
    private static final int MAX_LENGTH = 254;
    private static final Pattern FORMAT = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    public EmailAddress {
        if (value == null || value.isBlank()) {
            throw new InvalidEmailAddressException(InvalidEmailAddressException.Reason.MISSING);
        }
        value = value.strip().toLowerCase(Locale.ROOT);
        if (value.length() > MAX_LENGTH) {
            throw new InvalidEmailAddressException(InvalidEmailAddressException.Reason.TOO_LONG);
        }
        if (!FORMAT.matcher(value).matches()) {
            throw new InvalidEmailAddressException(InvalidEmailAddressException.Reason.MALFORMED);
        }
    }

    @Override
    public String toString() {
        return "EmailAddress[redacted]";
    }
}
