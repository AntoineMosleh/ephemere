package fr.ephemere.calls.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Instants are written in UTC on purpose: the expected Paris time is derived by hand in each comment,
 * so the tests do not reuse the time-zone logic under test. Paris is UTC+1 in winter and UTC+2 in summer.
 */
class OpeningHoursTests {

    private final OpeningHours openingHours = new OpeningHours();

    @ParameterizedTest(name = "{0} ({1} in Paris) is open")
    @CsvSource({
            "2026-12-10T17:00:00Z, 18:00 winter",
            "2026-12-10T22:30:00Z, 23:30 winter",
            "2026-12-10T23:00:00Z, 00:00 winter",
            "2026-12-11T00:59:00Z, 01:59 winter",
            "2026-07-10T16:00:00Z, 18:00 summer",
            "2026-07-10T23:59:00Z, 01:59 summer"
    })
    void should_be_open_from_6_pm_until_just_before_2_am_in_paris(Instant instant, String parisTime) {
        assertThat(openingHours.isOpenAt(instant)).isTrue();
    }

    @ParameterizedTest(name = "{0} ({1} in Paris) is closed")
    @CsvSource({
            "2026-12-10T16:59:00Z, 17:59 winter",
            "2026-12-11T01:00:00Z, 02:00 winter",
            "2026-12-10T11:00:00Z, 12:00 winter",
            "2026-07-10T15:59:00Z, 17:59 summer",
            "2026-07-11T00:00:00Z, 02:00 summer"
    })
    void should_be_closed_from_2_am_until_just_before_6_pm_in_paris(Instant instant, String parisTime) {
        assertThat(openingHours.isOpenAt(instant)).isFalse();
    }

    @ParameterizedTest(name = "spring forward: {0} ({1} in Paris) is open")
    @CsvSource({
            "2026-03-28T17:00:00Z, 18:00 CET on Saturday",
            "2026-03-29T00:59:00Z, '01:59 CET, the minute before clocks jump to 03:00 CEST'"
    })
    void should_be_open_on_the_night_clocks_go_forward(Instant instant, String parisTime) {
        assertThat(openingHours.isOpenAt(instant)).isTrue();
    }

    @ParameterizedTest(name = "spring forward: {0} ({1} in Paris) is closed")
    @CsvSource({
            "2026-03-29T01:00:00Z, '03:00 CEST, 02:00 never exists that night'",
            "2026-03-29T15:59:00Z, 17:59 CEST on Sunday"
    })
    void should_be_closed_after_clocks_go_forward(Instant instant, String parisTime) {
        assertThat(openingHours.isOpenAt(instant)).isFalse();
    }

    @ParameterizedTest(name = "fall back: {0} ({1} in Paris) is open")
    @CsvSource({
            "2026-10-24T23:59:00Z, 01:59 CEST",
            "2026-10-25T17:00:00Z, 18:00 CET on Sunday"
    })
    void should_be_open_on_the_night_clocks_go_back(Instant instant, String parisTime) {
        assertThat(openingHours.isOpenAt(instant)).isTrue();
    }

    @ParameterizedTest(name = "fall back: {0} ({1} in Paris) is closed")
    @CsvSource({
            "2026-10-25T00:00:00Z, 02:00 CEST",
            "2026-10-25T00:59:00Z, 02:59 CEST",
            "2026-10-25T01:00:00Z, '02:00 CET, the repeated hour does not reopen'",
            "2026-10-25T01:30:00Z, '02:30 CET, the repeated hour does not reopen'"
    })
    void should_stay_closed_during_the_repeated_hour_when_clocks_go_back(Instant instant, String parisTime) {
        assertThat(openingHours.isOpenAt(instant)).isFalse();
    }
}
