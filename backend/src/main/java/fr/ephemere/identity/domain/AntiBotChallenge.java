package fr.ephemere.identity.domain;

import java.time.Instant;
import java.util.Map;

/** A challenge for the anti-bot widget: its content is opaque and passed to the widget as is. */
public record AntiBotChallenge(Map<String, Object> content, Instant expiresAt) {

    public AntiBotChallenge {
        content = Map.copyOf(content);
    }
}
