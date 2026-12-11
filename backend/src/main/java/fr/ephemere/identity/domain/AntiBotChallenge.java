package fr.ephemere.identity.domain;

import java.time.Instant;
import java.util.Map;

public record AntiBotChallenge(Map<String, Object> content, Instant expiresAt) {
}
