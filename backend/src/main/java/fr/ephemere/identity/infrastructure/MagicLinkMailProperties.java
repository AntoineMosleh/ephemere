package fr.ephemere.identity.infrastructure;

import java.net.URI;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Magic link e-mail settings.
 *
 * @param frontUrl address of the front, to which the link leads
 * @param sender   sender of the e-mail
 */
@ConfigurationProperties("ephemere.magic-link")
record MagicLinkMailProperties(URI frontUrl, String sender) {
}
