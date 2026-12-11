package fr.ephemere.identity.application;

import fr.ephemere.identity.application.port.MagicLinkStore;
import fr.ephemere.identity.domain.MagicLinkTokenHash;
import fr.ephemere.identity.domain.PendingMagicLink;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Test double: keeps pending links in memory and records every save. */
final class InMemoryMagicLinkStore implements MagicLinkStore {

    record SavedLink(MagicLinkTokenHash hash, PendingMagicLink link, Duration timeToLive) {
    }

    final List<SavedLink> saved = new ArrayList<>();
    private final Map<MagicLinkTokenHash, PendingMagicLink> pending = new HashMap<>();

    @Override
    public void save(MagicLinkTokenHash hash, PendingMagicLink link, Duration timeToLive) {
        saved.add(new SavedLink(hash, link, timeToLive));
        pending.put(hash, link);
    }

    @Override
    public Optional<PendingMagicLink> take(MagicLinkTokenHash hash) {
        return Optional.ofNullable(pending.remove(hash));
    }
}
