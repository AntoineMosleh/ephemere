package fr.ephemere;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class EphemereApplicationTests {

    @Test
    void should_start_the_application_context() {
    }
}
