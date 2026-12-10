package fr.ephemere;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

/** Building the application image must never download Maven (ticket #89). */
class ApplicationImageTests {

    private static final Pattern MAVEN_BUILD_STAGE = Pattern.compile(
            "^FROM\\s+maven:(\\S+?)-eclipse-temurin-\\S+@sha256:[0-9a-f]{64}\\s+AS\\s+build\\s*$", Pattern.MULTILINE);
    private static final Pattern WRAPPER_MAVEN_VERSION = Pattern.compile("apache-maven-(\\S+?)-bin\\.zip");

    @Test
    void should_build_from_a_maven_image_pinned_by_digest_with_the_wrapper_version() throws IOException {
        String wrapperVersion = WRAPPER_MAVEN_VERSION.matcher(read(".mvn/wrapper/maven-wrapper.properties"))
                .results().map(match -> match.group(1)).findFirst().orElseThrow();

        assertThat(MAVEN_BUILD_STAGE.matcher(read("Dockerfile")).results().map(match -> match.group(1)))
                .containsExactly(wrapperVersion);
    }

    @Test
    void should_never_run_the_maven_wrapper_while_building_the_image() throws IOException {
        String instructions = read("Dockerfile").lines()
                .filter(line -> !line.stripLeading().startsWith("#"))
                .collect(Collectors.joining("\n"));

        assertThat(instructions).doesNotContain("mvnw");
    }

    private static String read(String path) throws IOException {
        return Files.readString(Path.of(path));
    }
}
