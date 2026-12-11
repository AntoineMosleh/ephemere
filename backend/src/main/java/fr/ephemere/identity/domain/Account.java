package fr.ephemere.identity.domain;

import fr.ephemere.identity.domain.InvalidFormException.Reason;
import fr.ephemere.identity.domain.InvalidFormException.Violation;
import java.time.Instant;
import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * The account of a person who completed the first sign-in (SPEC §4.1, ADR 0009).
 * Adulthood is declared (P7): a birth date giving 18 or more, and a certification. Consents keep their date.
 */
public record Account(AccountId id, EmailAddress email, LocalDate birthDate, Sex sex, Optional<Department> department,
        boolean showSexToInterlocutor, Instant adultCertifiedAt, Instant termsAcceptedAt) {

    private static final int ADULT_AGE = 18;
    /** The age changes at midnight in France, where the service runs. */
    private static final ZoneId PARIS = ZoneId.of("Europe/Paris");

    public static Account register(AccountId id, EmailAddress email, RegistrationForm form, Instant now) {
        Optional<Department> department = checkForm(form);
        if (!isAdultOn(form.birthDate(), LocalDate.ofInstant(now, PARIS))) {
            throw new UnderageException();
        }
        return new Account(id, email, form.birthDate(), form.sex(), department, form.showSexToInterlocutor(), now, now);
    }

    /** 18 years on the 18th birthday; born on 29 February, on 1 March of a common year. */
    private static boolean isAdultOn(LocalDate birthDate, LocalDate today) {
        return !birthDate.isAfter(today) && Period.between(birthDate, today).getYears() >= ADULT_AGE;
    }

    private static Optional<Department> checkForm(RegistrationForm form) {
        List<Violation> violations = new ArrayList<>();
        required(violations, "birthDate", form.birthDate());
        mustBeTrue(violations, "adultCertified", form.adultCertified());
        mustBeTrue(violations, "termsAccepted", form.termsAccepted());
        required(violations, "sex", form.sex());
        Optional<Department> department = department(violations, form.department());
        required(violations, "showSexToInterlocutor", form.showSexToInterlocutor());
        if (!violations.isEmpty()) {
            throw new InvalidFormException(violations);
        }
        return department;
    }

    private static void required(List<Violation> violations, String field, Object value) {
        if (value == null) {
            violations.add(new Violation(field, Reason.REQUIRED));
        }
    }

    private static void mustBeTrue(List<Violation> violations, String field, Boolean value) {
        if (value == null) {
            violations.add(new Violation(field, Reason.REQUIRED));
        } else if (!value) {
            violations.add(new Violation(field, Reason.MUST_BE_TRUE));
        }
    }

    private static Optional<Department> department(List<Violation> violations, String code) {
        if (code == null) {
            return Optional.empty();
        }
        try {
            return Optional.of(new Department(code));
        } catch (IllegalArgumentException exception) {
            violations.add(new Violation("department", Reason.INVALID_FORMAT));
            return Optional.empty();
        }
    }

    /** A department absent from the update is removed (contract). */
    public Account update(ProfileUpdate update) {
        List<Violation> violations = new ArrayList<>();
        Optional<Department> newDepartment = department(violations, update.department());
        required(violations, "showSexToInterlocutor", update.showSexToInterlocutor());
        if (!violations.isEmpty()) {
            throw new InvalidFormException(violations);
        }
        return new Account(id, email, birthDate, sex, newDepartment, update.showSexToInterlocutor(),
                adultCertifiedAt, termsAcceptedAt);
    }

    /** Personal data stays out of logs and error messages. */
    @Override
    public String toString() {
        return "Account[" + id + "]";
    }
}
