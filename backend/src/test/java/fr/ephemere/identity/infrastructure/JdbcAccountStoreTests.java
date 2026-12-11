package fr.ephemere.identity.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import fr.ephemere.TestcontainersConfiguration;
import fr.ephemere.identity.application.AlreadyRegisteredException;
import fr.ephemere.identity.application.port.AccountStore;
import fr.ephemere.identity.domain.Account;
import fr.ephemere.identity.domain.AccountId;
import fr.ephemere.identity.domain.EmailAddress;
import fr.ephemere.identity.domain.RegistrationForm;
import fr.ephemere.identity.domain.Sex;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

/** Accounts in PostgreSQL (ADR 0003), schema created by Flyway. */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class JdbcAccountStoreTests {

    /** PostgreSQL keeps microseconds. */
    private static final Instant NOW = Instant.parse("2026-12-10T19:00:00.123456Z");

    private final AccountStore store;

    @Autowired
    JdbcAccountStoreTests(AccountStore store) {
        this.store = store;
    }

    @Test
    void should_give_back_a_saved_account_with_every_field() {
        Account account = account(uniqueEmail(), new RegistrationForm(LocalDate.parse("1998-04-12"), true, true, Sex.FEMALE, "2A", true));

        store.add(account);

        assertThat(store.findByEmail(account.email())).contains(account);
    }

    @Test
    void should_give_back_an_account_without_department() {
        Account account = account(uniqueEmail(), new RegistrationForm(LocalDate.parse("1990-01-31"), true, true, Sex.UNDISCLOSED, null, false));

        store.add(account);

        assertThat(store.findByEmail(account.email())).contains(account);
    }

    @Test
    void should_find_nothing_for_an_unknown_email() {
        assertThat(store.findByEmail(uniqueEmail())).isEmpty();
    }

    @Test
    void should_refuse_a_second_account_for_the_same_email() {
        EmailAddress email = uniqueEmail();
        store.add(account(email, adult()));

        assertThatThrownBy(() -> store.add(account(email, adult()))).isInstanceOf(AlreadyRegisteredException.class);
    }

    private static Account account(EmailAddress email, RegistrationForm form) {
        return Account.register(new AccountId(UUID.randomUUID()), email, form, NOW.truncatedTo(ChronoUnit.MICROS));
    }

    private static RegistrationForm adult() {
        return new RegistrationForm(LocalDate.parse("1998-04-12"), true, true, Sex.MALE, null, false);
    }

    private static EmailAddress uniqueEmail() {
        return new EmailAddress("account-" + UUID.randomUUID() + "@example.org");
    }
}
