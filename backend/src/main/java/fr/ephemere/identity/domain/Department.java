package fr.ephemere.identity.domain;

import java.util.regex.Pattern;

/** French department, by its official code: 01 to 19, 2A, 2B, 21 to 95, 971 to 974, 976 (contract). */
public record Department(String code) {

    private static final Pattern OFFICIAL_CODE = Pattern.compile("0[1-9]|1[0-9]|2[1-9AB]|[3-8][0-9]|9[0-5]|97[1-46]");

    public Department {
        if (code == null || !OFFICIAL_CODE.matcher(code).matches()) {
            throw new IllegalArgumentException("Not an official department code");
        }
    }
}
