package fr.ephemere.shared;

import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * The single source of time (CLAUDE.md): code asks this clock, never LocalDateTime.now(),
 * so that tests can fix the time. UTC: each rule converts to its own zone, such as Paris for opening hours.
 */
@Configuration(proxyBeanMethods = false)
class ClockConfiguration {

    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }
}
