package fr.ephemere.identity.infrastructure;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("ephemere.rate-limit")
record RateLimitProperties(String keySecret) {
}
