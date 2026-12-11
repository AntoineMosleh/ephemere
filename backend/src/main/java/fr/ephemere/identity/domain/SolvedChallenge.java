package fr.ephemere.identity.domain;

import java.time.Instant;

public record SolvedChallenge(String signature, Instant expiresAt) {
}
