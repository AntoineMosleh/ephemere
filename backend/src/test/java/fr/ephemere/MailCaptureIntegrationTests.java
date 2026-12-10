package fr.ephemere;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.BooleanNode;

/** Local e-mails go to Mailpit (ticket #78): captured for tests, never delivered. */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class MailCaptureIntegrationTests {

    private final JavaMailSender mailSender;

    @Autowired
    MailCaptureIntegrationTests(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Test
    void should_capture_an_email_sent_by_the_application() throws Exception {
        SimpleMailMessage mail = new SimpleMailMessage();
        mail.setFrom("no-reply@ephemere.test");
        mail.setTo("capture-probe@example.test");
        mail.setSubject("Capture probe");
        mail.setText("Test-only body.");

        mailSender.send(mail);

        JsonNode found = Mailpit.get("/api/v1/search?query=to:capture-probe@example.test");
        assertThat(found.path("messages_count").asInt()).isEqualTo(1);
        assertThat(found.path("messages").path(0).path("Subject").asString()).isEqualTo("Capture probe");
    }

    @Test
    void should_never_relay_captured_emails_outside() throws Exception {
        JsonNode settings = Mailpit.get("/api/v1/webui");

        // Compared with a node, not asBoolean(): a missing field must fail the test, not read as false.
        assertThat(settings.path("MessageRelay").path("Enabled")).isEqualTo(BooleanNode.FALSE);
    }
}
