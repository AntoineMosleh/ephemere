package fr.ephemere.identity.domain;

import java.time.LocalDate;

/**
 * What a person fills in at the first sign-in (P15), as received: any field may be missing.
 * {@link Account#register} checks it.
 */
public record RegistrationForm(LocalDate birthDate, Boolean adultCertified, Boolean termsAccepted, Sex sex,
        String department, Boolean showSexToInterlocutor) {
}
