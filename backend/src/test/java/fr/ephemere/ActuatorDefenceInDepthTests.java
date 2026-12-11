package fr.ephemere;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.client.RestTestClient;

/**
 * Simulates a configuration mistake that exposes every endpoint over HTTP:
 * endpoints must stay unreachable because their access is denied, not merely unexposed.
 */
@Import(TestcontainersConfiguration.class)
@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "management.endpoints.web.exposure.include=*")
@AutoConfigureRestTestClient
class ActuatorDefenceInDepthTests {

    private final RestTestClient client;

    @Autowired
    ActuatorDefenceInDepthTests(RestTestClient client) {
        this.client = client;
    }

    @Test
    void should_keep_health_reachable() {
        client.get().uri("/actuator/health")
                .exchange()
                .expectStatus().isOk();
    }

    @Test
    void should_refuse_a_state_changing_request_without_csrf_token() {
        client.post().uri("/actuator/health")
                .exchange()
                .expectStatus().isForbidden();
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "info", "env", "beans", "metrics", "loggers", "configprops", "mappings", "heapdump", "threaddump"})
    void should_keep_other_endpoints_unreachable_even_when_exposed_by_mistake(String endpoint) {
        client.get().uri("/actuator/" + endpoint)
                .exchange()
                .expectStatus().isNotFound();
    }
}
