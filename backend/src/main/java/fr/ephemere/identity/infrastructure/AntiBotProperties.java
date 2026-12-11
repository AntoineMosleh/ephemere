package fr.ephemere.identity.infrastructure;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Anti-bot settings (ticket #96). There is deliberately no switch to turn the check off.
 *
 * @param challengeSecret HMAC secret that signs the challenges, so that nobody else can issue one
 */
@ConfigurationProperties("ephemere.anti-bot")
record AntiBotProperties(String challengeSecret) {

    AntiBotProperties {
        SecretSetting.require(challengeSecret, "ephemere.anti-bot.challenge-secret");
    }

    @Override
    public String toString() {
        return "AntiBotProperties[challengeSecret=***]";
    }
}
