package fr.ephemere.identity.infrastructure;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("ephemere.anti-bot")
record AntiBotProperties(String challengeSecret) {
}
