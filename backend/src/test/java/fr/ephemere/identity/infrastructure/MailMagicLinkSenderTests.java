package fr.ephemere.identity.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;

import fr.ephemere.Mailpit;
import fr.ephemere.TestcontainersConfiguration;
import fr.ephemere.identity.application.port.MagicLinkSender;
import fr.ephemere.identity.domain.EmailAddress;
import fr.ephemere.identity.domain.MagicLinkPolicy;
import fr.ephemere.identity.domain.MagicLinkToken;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

/** The e-mail is read back from Mailpit (ticket #78), as a person would receive it. */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class MailMagicLinkSenderTests {

    private static final MagicLinkToken TOKEN = new MagicLinkToken("Test-only-token_0123456789abcdefghijklmnopq");

    private final MagicLinkSender sender;

    @Autowired
    MailMagicLinkSenderTests(MagicLinkSender sender) {
        this.sender = sender;
    }

    @Test
    void should_send_the_link_to_the_front_sign_in_page_with_the_token_in_the_fragment() throws Exception {
        EmailAddress recipient = uniqueRecipient();

        sender.send(recipient, TOKEN);

        assertThat(Mailpit.textReceivedBy(recipient.value()))
                .contains("http://localhost:4200/connexion#token=Test-only-token_0123456789abcdefghijklmnopq");
    }

    @Test
    void should_contain_no_data_other_than_the_link() throws Exception {
        EmailAddress recipient = uniqueRecipient();

        sender.send(recipient, TOKEN);

        assertThat(Mailpit.textReceivedBy(recipient.value())).doesNotContain(recipient.value());
    }

    @Test
    void should_announce_the_validity_defined_by_the_magic_link_policy() throws Exception {
        EmailAddress recipient = uniqueRecipient();

        sender.send(recipient, TOKEN);

        assertThat(Mailpit.textReceivedBy(recipient.value()))
                .contains("valable " + MagicLinkPolicy.VALIDITY.toMinutes() + " minutes");
    }

    private static EmailAddress uniqueRecipient() {
        return new EmailAddress("sender-" + UUID.randomUUID() + "@example.test");
    }
}
