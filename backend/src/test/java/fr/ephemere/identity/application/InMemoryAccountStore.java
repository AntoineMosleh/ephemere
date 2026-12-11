package fr.ephemere.identity.application;

import fr.ephemere.identity.application.port.AccountStore;
import fr.ephemere.identity.domain.Account;
import fr.ephemere.identity.domain.EmailAddress;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** Test double of the account store, with the same duplicate rule as the database's unique e-mail. */
class InMemoryAccountStore implements AccountStore {

    private final Map<EmailAddress, Account> accounts = new HashMap<>();

    @Override
    public void add(Account account) {
        if (accounts.putIfAbsent(account.email(), account) != null) {
            throw new AlreadyRegisteredException();
        }
    }

    @Override
    public void update(Account account) {
        accounts.replace(account.email(), account);
    }

    @Override
    public Optional<Account> findByEmail(EmailAddress email) {
        return Optional.ofNullable(accounts.get(email));
    }
}
