package fr.ephemere.identity.web;

import fr.ephemere.identity.domain.Account;
import fr.ephemere.identity.domain.Department;
import fr.ephemere.identity.domain.RegistrationForm;
import fr.ephemere.identity.domain.Sex;
import fr.ephemere.shared.api.model.ProfileDto;
import fr.ephemere.shared.api.model.RegistrationDto;
import fr.ephemere.shared.api.model.SexDto;

/** Between the generated contract types and the identity domain. */
final class RegistrationMapping {

    private RegistrationMapping() {
    }

    static RegistrationForm form(RegistrationDto dto) {
        return new RegistrationForm(dto.getBirthDate(), dto.getAdultCertified(), dto.getTermsAccepted(),
                dto.getSex() == null ? null : Sex.valueOf(dto.getSex().getValue()),
                dto.getDepartment(), dto.getShowSexToInterlocutor());
    }

    static ProfileDto profile(Account account) {
        ProfileDto profile = new ProfileDto(account.birthDate(), SexDto.fromValue(account.sex().name()),
                account.showSexToInterlocutor());
        profile.setDepartment(account.department().map(Department::code).orElse(null));
        return profile;
    }
}
