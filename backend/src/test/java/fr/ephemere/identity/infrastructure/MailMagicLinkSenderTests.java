package fr.ephemere.identity.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;

import fr.ephemere.TestcontainersConfiguration;
import fr.ephemere.identity.application.port.MagicLinkSender;
import fr.ephemere.identity.domain.EmailAddress;
import fr.ephemere.identity.domain.MagicLinkToken;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/** The e-mail is read back from Mailpit (ticket #78), as a person would receive it. */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class MailMagicLinkSenderTests {

    private static final JsonMapper JSON = JsonMapper.builder().build();
    private static final EmailAddress RECIPIENT = new EmailAddress("magic-link-probe@example.test");
    private static final MagicLinkToken TOKEN = new MagicLinkToken("Test-only-token_0123456789abcdefghijklmnopq");

    private final MagicLinkSender sender;

    @Autowired
    MailMagicLinkSenderTests(MagicLinkSender sender) {
        this.sender = sender;
    }

    @Test
    void should_send_the_link_to_the_front_sign_in_page_with_the_token_in_the_fragment() throws Exception {
        sender.send(RECIPIENT, TOKEN);

        assertThat(lastTextReceivedBy(RECIPIENT))
                .contains("http://localhost:4200/connexion#token=Test-only-token_0123456789abcdefghijklmnopq");
    }

    @Test
    void should_contain_no_data_other_than_the_link() throws Exception {
        sender.send(RECIPIENT, TOKEN);

        assertThat(lastTextReceivedBy(RECIPIENT)).doesNotContain(RECIPIENT.value());
    }

    private static String lastTextReceivedBy(EmailAddress recipient) throws IOException, InterruptedException {
        JsonNode found = mailpit("/api/v1/search?query=to:" + recipient.value());
        String id = found.path("messages").path(0).path("ID").asString();
        return mailpit("/api/v1/message/" + id).path("Text").asString();
    }

    private static JsonNode mailpit(String path) throws IOException, InterruptedException {
        try (HttpClient client = HttpClient.newHttpClient()) {
            HttpRequest request = HttpRequest.newBuilder(URI.create(TestcontainersConfiguration.mailpitApiUrl() + path))
                    .build();
            return JSON.readTree(client.send(request, HttpResponse.BodyHandlers.ofString()).body());
        }
    }
}
