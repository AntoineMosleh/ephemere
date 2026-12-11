package fr.ephemere.identity.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import fr.ephemere.identity.domain.InvalidFormException.Reason;
import fr.ephemere.identity.domain.InvalidFormException.Violation;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.UUID;
import java.util.stream.Stream;
import java.lang.reflect.RecordComponent;
import org.junit.jupiter.api.Test;

/** Profile changes after the first sign-in (SPEC §4.1, ticket #55). */
class ProfileUpdateTests {

    private static final Instant REGISTERED_AT = Instant.parse("2026-12-10T19:00:00Z");
    private static final Account ACCOUNT = Account.register(
            new AccountId(UUID.fromString("7b0e8a52-3c1f-4d7e-9a6b-2f4c1d8e5a90")),
            new EmailAddress("personne@example.org"),
            new RegistrationForm(LocalDate.parse("1998-04-12"), true, true, Sex.FEMALE, "69", false),
            REGISTERED_AT);

    @Test
    void should_offer_neither_the_sex_nor_the_birth_date_to_change() {
        Stream<String> fields = Arrays.stream(ProfileUpdate.class.getRecordComponents()).map(RecordComponent::getName);

        assertThat(fields).containsExactly("department", "showSexToInterlocutor");
    }

    @Test
    void should_change_the_department_and_the_display_choice() {
        Account updated = ACCOUNT.update(new ProfileUpdate("2B", true));

        assertThat(updated.department()).contains(new Department("2B"));
        assertThat(updated.showSexToInterlocutor()).isTrue();
    }

    @Test
    void should_remove_the_department_when_it_is_absent() {
        Account updated = ACCOUNT.update(new ProfileUpdate(null, false));

        assertThat(updated.department()).isEmpty();
    }

    @Test
    void should_keep_everything_else() {
        Account updated = ACCOUNT.update(new ProfileUpdate("2B", true));

        assertThat(updated.id()).isEqualTo(ACCOUNT.id());
        assertThat(updated.email()).isEqualTo(ACCOUNT.email());
        assertThat(updated.birthDate()).isEqualTo(ACCOUNT.birthDate());
        assertThat(updated.sex()).isEqualTo(Sex.FEMALE);
        assertThat(updated.adultCertifiedAt()).isEqualTo(REGISTERED_AT);
        assertThat(updated.termsAcceptedAt()).isEqualTo(REGISTERED_AT);
    }

    @Test
    void should_require_the_display_choice() {
        assertThatThrownBy(() -> ACCOUNT.update(new ProfileUpdate("69", null)))
                .isInstanceOfSatisfying(InvalidFormException.class, exception -> assertThat(exception.violations())
                        .containsExactly(new Violation("showSexToInterlocutor", Reason.REQUIRED)));
    }

    @Test
    void should_refuse_a_department_that_does_not_exist() {
        assertThatThrownBy(() -> ACCOUNT.update(new ProfileUpdate("20", true)))
                .isInstanceOfSatisfying(InvalidFormException.class, exception -> assertThat(exception.violations())
                        .containsExactly(new Violation("department", Reason.INVALID_FORMAT)));
    }
}
