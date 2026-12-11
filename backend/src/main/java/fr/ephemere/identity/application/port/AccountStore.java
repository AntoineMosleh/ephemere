package fr.ephemere.identity.application.port;

import fr.ephemere.identity.domain.Account;
import fr.ephemere.identity.domain.EmailAddress;
import java.util.Optional;

/** Accounts of people who completed their first sign-in (ADR 0003: PostgreSQL). */
public interface AccountStore {

    /** @throws fr.ephemere.identity.application.AlreadyRegisteredException if the e-mail already has an account */
    void add(Account account);

    Optional<Account> findByEmail(EmailAddress email);
}
