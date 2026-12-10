package fr.ephemere.calls.domain;

import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;

/**
 * The service opens at 6 pm and closes at 2 am, Paris time.
 * The window spans midnight, so it is open after the opening time or before the closing time.
 */
public final class OpeningHours {

    private static final ZoneId PARIS = ZoneId.of("Europe/Paris");
    private static final LocalTime OPENS_AT = LocalTime.of(18, 0);
    private static final LocalTime CLOSES_AT = LocalTime.of(2, 0);

    public boolean isOpenAt(Instant instant) {
        LocalTime parisTime = instant.atZone(PARIS).toLocalTime();
        return !parisTime.isBefore(OPENS_AT) || parisTime.isBefore(CLOSES_AT);
    }
}
