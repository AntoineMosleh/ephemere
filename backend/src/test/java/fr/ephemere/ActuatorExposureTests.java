package fr.ephemere;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.client.RestTestClient;

@Import(TestcontainersConfiguration.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
class ActuatorExposureTests {

    private final RestTestClient client;

    @Autowired
    ActuatorExposureTests(RestTestClient client) {
        this.client = client;
    }

    @Test
    void should_expose_health_status_without_details() {
        client.get().uri("/actuator/health")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.status").isEqualTo("UP")
                .jsonPath("$.components").doesNotExist()
                .jsonPath("$.details").doesNotExist();
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "info", "env", "beans", "metrics", "loggers", "configprops", "mappings", "heapdump", "threaddump"})
    void should_not_expose_other_endpoints_over_http(String endpoint) {
        client.get().uri("/actuator/" + endpoint)
                .exchange()
                .expectStatus().isNotFound();
    }
}
