package fr.ephemere.identity.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import fr.ephemere.identity.domain.Account;
import fr.ephemere.identity.domain.Department;
import fr.ephemere.identity.domain.EmailAddress;
import fr.ephemere.identity.domain.ProfileUpdate;
import fr.ephemere.identity.domain.RegistrationForm;
import fr.ephemere.identity.domain.Sex;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class UpdateProfileTests {

    private static final EmailAddress EMAIL = new EmailAddress("personne@example.org");

    private final InMemoryAccountStore store = new InMemoryAccountStore();
    private final UpdateProfile updateProfile = new UpdateProfile(store);
    private final FindAccount findAccount = new FindAccount(store);

    @Test
    void should_save_the_updated_profile() {
        register();

        Account updated = updateProfile.update(EMAIL, new ProfileUpdate("2A", true));

        assertThat(findAccount.registered(EMAIL)).isEqualTo(updated);
        assertThat(updated.department()).contains(new Department("2A"));
    }

    @Test
    void should_require_a_completed_first_sign_in_to_update() {
        assertThatThrownBy(() -> updateProfile.update(EMAIL, new ProfileUpdate(null, false)))
                .isInstanceOf(RegistrationRequiredException.class);
    }

    @Test
    void should_require_a_completed_first_sign_in_to_read() {
        assertThatThrownBy(() -> findAccount.registered(EMAIL)).isInstanceOf(RegistrationRequiredException.class);
    }

    private void register() {
        new RegisterAccount(store, Clock.fixed(Instant.parse("2026-12-10T19:00:00Z"), ZoneOffset.UTC))
                .register(EMAIL, new RegistrationForm(LocalDate.parse("1998-04-12"), true, true, Sex.MALE, "69", false));
    }
}
