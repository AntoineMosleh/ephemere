package fr.ephemere;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/** Reads what the Mailpit test container captured, through its REST API. */
public final class Mailpit {

    private static final JsonMapper JSON = JsonMapper.builder().build();

    private Mailpit() {
    }

    /** Text of the single e-mail received by {@code address}; fails if there is none or more than one. */
    public static String textReceivedBy(String address) throws IOException, InterruptedException {
        JsonNode found = get("/api/v1/search?query=to:" + address);
        assertThat(found.path("messages_count").asInt()).as("e-mails received by " + address).isEqualTo(1);
        String id = found.path("messages").path(0).path("ID").asString();
        return get("/api/v1/message/" + id).path("Text").asString();
    }

    public static JsonNode get(String path) throws IOException, InterruptedException {
        try (HttpClient client = HttpClient.newHttpClient()) {
            HttpRequest request = HttpRequest.newBuilder(URI.create(TestcontainersConfiguration.mailpitApiUrl() + path))
                    .build();
            return JSON.readTree(client.send(request, HttpResponse.BodyHandlers.ofString()).body());
        }
    }
}
