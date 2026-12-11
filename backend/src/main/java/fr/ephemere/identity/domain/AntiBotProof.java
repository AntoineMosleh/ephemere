package fr.ephemere.identity.domain;

import java.util.Optional;

public record AntiBotProof(String value) {

    public static Optional<AntiBotProof> of(String raw) {
        return Optional.empty();
    }
}
