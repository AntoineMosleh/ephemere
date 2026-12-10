package fr.ephemere;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import org.junit.jupiter.api.Test;
import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.core.env.PropertySource;
import org.springframework.core.io.ClassPathResource;

/**
 * Without an explicit setting, e-mails can only reach the local capture tool (ticket #78):
 * a forgotten production setting fails to send instead of reaching an unexpected server.
 */
class MailConfigurationTests {

    @Test
    void should_send_emails_to_the_local_capture_tool_by_default() throws IOException {
        PropertySource<?> defaults = new YamlPropertySourceLoader()
                .load("defaults", new ClassPathResource("application.yaml"))
                .getFirst();

        assertThat(defaults.getProperty("spring.mail.host")).hasToString("localhost");
        assertThat(defaults.getProperty("spring.mail.port")).hasToString("1025");
    }
}
