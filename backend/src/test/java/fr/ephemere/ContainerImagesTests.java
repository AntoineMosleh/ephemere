package fr.ephemere;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

/** The integration tests must run the exact images of compose.yaml, digest included. */
class ContainerImagesTests {

    private static final Pattern IMAGE = Pattern.compile("^\\s*image:\\s*(\\S+)\\s*$", Pattern.MULTILINE);

    @Test
    void should_use_the_same_images_as_docker_compose() throws IOException {
        String compose = Files.readString(Path.of("../compose.yaml"));

        assertThat(IMAGE.matcher(compose).results().map(match -> match.group(1)))
                .contains(TestcontainersConfiguration.POSTGRES_IMAGE, TestcontainersConfiguration.REDIS_IMAGE,
                        TestcontainersConfiguration.MAILPIT_IMAGE);
    }
}
