package fr.ephemere;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModule;
import org.springframework.modulith.core.ApplicationModules;

class ModularityTests {

    private final ApplicationModules modules = ApplicationModules.of(EphemereApplication.class);

    @Test
    void should_respect_module_boundaries() {
        modules.verify();
    }

    @Test
    void should_detect_the_six_modules_of_adr_0001() {
        assertThat(modules.stream().map(ApplicationModule::getIdentifier).map(Object::toString))
                .containsExactlyInAnyOrder("identity", "calls", "chat", "moderation", "admin", "shared", "billing");
    }
}
