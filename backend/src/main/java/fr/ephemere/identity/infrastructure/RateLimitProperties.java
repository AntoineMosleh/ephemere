package fr.ephemere.identity.infrastructure;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Rate limit settings (ADR 0015).
 *
 * @param keySecret HMAC secret applied to every rate limit key, so that an IP or e-mail address cannot be found
 *                  back from Redis by trying every value
 */
@ConfigurationProperties("ephemere.rate-limit")
record RateLimitProperties(String keySecret) {

    RateLimitProperties {
        SecretSetting.require(keySecret, "ephemere.rate-limit.key-secret");
    }

    @Override
    public String toString() {
        return "RateLimitProperties[keySecret=***]";
    }
}
