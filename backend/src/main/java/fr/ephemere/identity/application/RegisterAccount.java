package fr.ephemere.identity.application;

import fr.ephemere.identity.application.port.AccountStore;
import fr.ephemere.identity.domain.Account;
import fr.ephemere.identity.domain.AccountId;
import fr.ephemere.identity.domain.EmailAddress;
import fr.ephemere.identity.domain.RegistrationForm;
import java.time.Clock;
import org.springframework.stereotype.Service;

/** Completes the first sign-in of a signed-in person (SPEC §4.1, P7, P15). */
@Service
public class RegisterAccount {

    private final AccountStore store;
    private final Clock clock;

    public RegisterAccount(AccountStore store, Clock clock) {
        this.store = store;
        this.clock = clock;
    }

    /** The store refuses a second account for the same e-mail, even for simultaneous requests. */
    public Account register(EmailAddress email, RegistrationForm form) {
        Account account = Account.register(AccountId.random(), email, form, clock.instant());
        store.add(account);
        return account;
    }
}
