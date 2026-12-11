package fr.ephemere.identity.application;

import fr.ephemere.identity.application.port.AccountStore;
import fr.ephemere.identity.domain.Account;
import fr.ephemere.identity.domain.EmailAddress;
import fr.ephemere.identity.domain.ProfileUpdate;
import org.springframework.stereotype.Service;

/** Changes the changeable fields of one's own profile: department and display of the sex (ticket #55). */
@Service
public class UpdateProfile {

    private final AccountStore store;
    private final FindAccount findAccount;

    public UpdateProfile(AccountStore store) {
        this.store = store;
        this.findAccount = new FindAccount(store);
    }

    public Account update(EmailAddress email, ProfileUpdate update) {
        Account updated = findAccount.registered(email).update(update);
        store.update(updated);
        return updated;
    }
}
