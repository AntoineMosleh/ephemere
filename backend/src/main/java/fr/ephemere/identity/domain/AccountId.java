package fr.ephemere.identity.domain;

import java.util.Objects;
import java.util.UUID;

/** Identifier of an account, random so that it reveals neither an order nor a count. */
public record AccountId(UUID value) {

    public AccountId {
        Objects.requireNonNull(value);
    }

    public static AccountId random() {
        return new AccountId(UUID.randomUUID());
    }
}
