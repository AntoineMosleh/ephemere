package fr.ephemere.identity.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import fr.ephemere.identity.domain.Account;
import fr.ephemere.identity.domain.EmailAddress;
import fr.ephemere.identity.domain.RegistrationForm;
import fr.ephemere.identity.domain.Sex;
import fr.ephemere.identity.domain.UnderageException;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class RegisterAccountTests {

    private static final Instant NOW = Instant.parse("2026-12-10T19:00:00Z");
    private static final EmailAddress EMAIL = new EmailAddress("personne@example.org");
    private static final RegistrationForm ADULT =
            new RegistrationForm(LocalDate.parse("1998-04-12"), true, true, Sex.FEMALE, "69", false);

    private final InMemoryAccountStore store = new InMemoryAccountStore();
    private final RegisterAccount registerAccount = new RegisterAccount(store, Clock.fixed(NOW, ZoneOffset.UTC));
    private final FindAccount findAccount = new FindAccount(store);

    @Test
    void should_save_the_account_of_the_signed_in_person() {
        Account account = registerAccount.register(EMAIL, ADULT);

        assertThat(findAccount.byEmail(EMAIL)).contains(account);
    }

    @Test
    void should_date_the_consent_with_the_injected_clock() {
        Account account = registerAccount.register(EMAIL, ADULT);

        assertThat(account.termsAcceptedAt()).isEqualTo(NOW);
        assertThat(account.adultCertifiedAt()).isEqualTo(NOW);
    }

    @Test
    void should_give_each_account_its_own_identifier() {
        Account first = registerAccount.register(EMAIL, ADULT);
        Account second = registerAccount.register(new EmailAddress("autre@example.org"), ADULT);

        assertThat(first.id()).isNotEqualTo(second.id());
    }

    @Test
    void should_refuse_a_second_registration() {
        registerAccount.register(EMAIL, ADULT);

        assertThatThrownBy(() -> registerAccount.register(EMAIL, ADULT)).isInstanceOf(AlreadyRegisteredException.class);
    }

    @Test
    void should_save_nothing_for_an_underage_person() {
        RegistrationForm underage = new RegistrationForm(LocalDate.parse("2010-01-01"), true, true, Sex.MALE, null, false);

        assertThatThrownBy(() -> registerAccount.register(EMAIL, underage)).isInstanceOf(UnderageException.class);
        assertThat(findAccount.byEmail(EMAIL)).isEmpty();
    }
}
