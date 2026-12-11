package fr.ephemere.identity.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import fr.ephemere.identity.domain.InvalidRegistrationException.Reason;
import fr.ephemere.identity.domain.InvalidRegistrationException.Violation;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

/** First sign-in (SPEC §4.1, P7, P15): declared adulthood, dated consent. */
class AccountRegistrationTests {

    /** 20:00 in Paris on 10 December 2026. */
    private static final Instant NOW = Instant.parse("2026-12-10T19:00:00Z");
    private static final AccountId ID = new AccountId(UUID.fromString("7b0e8a52-3c1f-4d7e-9a6b-2f4c1d8e5a90"));
    private static final EmailAddress EMAIL = new EmailAddress("personne@example.org");

    @Test
    void should_register_a_person_who_turns_18_today_in_paris() {
        Account account = Account.register(ID, EMAIL, form(LocalDate.parse("2008-12-10")), NOW);

        assertThat(account.birthDate()).isEqualTo(LocalDate.parse("2008-12-10"));
    }

    @Test
    void should_refuse_a_person_who_turns_18_tomorrow() {
        assertThatThrownBy(() -> Account.register(ID, EMAIL, form(LocalDate.parse("2008-12-11")), NOW))
                .isInstanceOf(UnderageException.class);
    }

    @Test
    void should_count_the_age_with_the_date_in_paris_not_in_utc() {
        Instant justAfterMidnightInParis = Instant.parse("2026-12-10T23:30:00Z");

        Account account = Account.register(ID, EMAIL, form(LocalDate.parse("2008-12-11")), justAfterMidnightInParis);

        assertThat(account.birthDate()).isEqualTo(LocalDate.parse("2008-12-11"));
    }

    @Test
    void should_make_a_person_born_on_29_february_adult_on_1_march_of_a_common_year() {
        RegistrationForm bornOnLeapDay = form(LocalDate.parse("2008-02-29"));

        assertThatThrownBy(() -> Account.register(ID, EMAIL, bornOnLeapDay, Instant.parse("2026-02-28T12:00:00Z")))
                .isInstanceOf(UnderageException.class);
        assertThat(Account.register(ID, EMAIL, bornOnLeapDay, Instant.parse("2026-03-01T12:00:00Z"))).isNotNull();
    }

    @Test
    void should_refuse_a_birth_date_in_the_future() {
        assertThatThrownBy(() -> Account.register(ID, EMAIL, form(LocalDate.parse("2030-01-01")), NOW))
                .isInstanceOf(UnderageException.class);
    }

    @Test
    void should_record_the_certification_and_the_consent_with_their_date() {
        Account account = Account.register(ID, EMAIL, form(LocalDate.parse("1998-04-12")), NOW);

        assertThat(account.id()).isEqualTo(ID);
        assertThat(account.email()).isEqualTo(EMAIL);
        assertThat(account.adultCertifiedAt()).isEqualTo(NOW);
        assertThat(account.termsAcceptedAt()).isEqualTo(NOW);
    }

    @Test
    void should_record_the_declared_profile() {
        RegistrationForm form = new RegistrationForm(LocalDate.parse("1998-04-12"), true, true, Sex.FEMALE, "2A", true);

        Account account = Account.register(ID, EMAIL, form, NOW);

        assertThat(account.sex()).isEqualTo(Sex.FEMALE);
        assertThat(account.department()).contains(new Department("2A"));
        assertThat(account.showSexToInterlocutor()).isTrue();
    }

    @Test
    void should_accept_a_registration_without_department() {
        Account account = Account.register(ID, EMAIL, form(LocalDate.parse("1998-04-12")), NOW);

        assertThat(account.department()).isEqualTo(Optional.empty());
    }

    @Test
    void should_refuse_unchecked_certification_and_terms() {
        RegistrationForm unchecked = new RegistrationForm(LocalDate.parse("1998-04-12"), false, false, Sex.MALE, null, false);

        assertThatThrownBy(() -> Account.register(ID, EMAIL, unchecked, NOW))
                .isInstanceOfSatisfying(InvalidRegistrationException.class, exception -> assertThat(exception.violations())
                        .containsExactly(
                                new Violation("adultCertified", Reason.MUST_BE_TRUE),
                                new Violation("termsAccepted", Reason.MUST_BE_TRUE)));
    }

    @Test
    void should_name_every_missing_field() {
        RegistrationForm empty = new RegistrationForm(null, null, null, null, null, null);

        assertThatThrownBy(() -> Account.register(ID, EMAIL, empty, NOW))
                .isInstanceOfSatisfying(InvalidRegistrationException.class, exception -> assertThat(exception.violations())
                        .containsExactly(
                                new Violation("birthDate", Reason.REQUIRED),
                                new Violation("adultCertified", Reason.REQUIRED),
                                new Violation("termsAccepted", Reason.REQUIRED),
                                new Violation("sex", Reason.REQUIRED),
                                new Violation("showSexToInterlocutor", Reason.REQUIRED)));
    }

    @Test
    void should_refuse_a_department_that_does_not_exist() {
        RegistrationForm form = new RegistrationForm(LocalDate.parse("1998-04-12"), true, true, Sex.MALE, "20", false);

        assertThatThrownBy(() -> Account.register(ID, EMAIL, form, NOW))
                .isInstanceOfSatisfying(InvalidRegistrationException.class, exception -> assertThat(exception.violations())
                        .containsExactly(new Violation("department", Reason.INVALID_FORMAT)));
    }

    @Test
    void should_check_the_form_before_the_age() {
        RegistrationForm underageWithoutConsent = new RegistrationForm(LocalDate.parse("2015-01-01"), true, false, Sex.MALE, null, false);

        assertThatThrownBy(() -> Account.register(ID, EMAIL, underageWithoutConsent, NOW))
                .isInstanceOf(InvalidRegistrationException.class);
    }

    @Test
    void should_never_print_the_birth_date_or_the_email() {
        Account account = Account.register(ID, EMAIL, form(LocalDate.parse("1998-04-12")), NOW);

        assertThat(account.toString()).doesNotContain("1998", "personne@example.org");
    }

    private static RegistrationForm form(LocalDate birthDate) {
        return new RegistrationForm(birthDate, true, true, Sex.UNDISCLOSED, null, false);
    }
}
