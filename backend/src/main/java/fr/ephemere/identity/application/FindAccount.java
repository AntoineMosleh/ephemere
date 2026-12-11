package fr.ephemere.identity.application;

import fr.ephemere.identity.application.port.AccountStore;
import fr.ephemere.identity.domain.Account;
import fr.ephemere.identity.domain.EmailAddress;
import java.util.Optional;
import org.springframework.stereotype.Service;

/** The account of a signed-in person, if the first sign-in is completed. */
@Service
public class FindAccount {

    private final AccountStore store;

    public FindAccount(AccountStore store) {
        this.store = store;
    }

    /** @throws RegistrationRequiredException if the first sign-in is not completed */
    public Account registered(EmailAddress email) {
        return byEmail(email).orElseThrow(RegistrationRequiredException::new);
    }

    public Optional<Account> byEmail(EmailAddress email) {
        return store.findByEmail(email);
    }
}
