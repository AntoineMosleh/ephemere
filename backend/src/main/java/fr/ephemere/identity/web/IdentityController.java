package fr.ephemere.identity.web;

import fr.ephemere.identity.antibot.AntiBotVerification;
import fr.ephemere.identity.application.FindAccount;
import fr.ephemere.identity.application.RegisterAccount;
import fr.ephemere.identity.application.RequestMagicLink;
import fr.ephemere.identity.application.UpdateProfile;
import fr.ephemere.identity.application.UseMagicLink;
import fr.ephemere.identity.domain.Account;
import fr.ephemere.identity.domain.EmailAddress;
import fr.ephemere.identity.domain.MagicLinkToken;
import fr.ephemere.identity.domain.ProfileUpdate;
import fr.ephemere.shared.api.IdentityApi;
import fr.ephemere.shared.api.model.MagicLinkRequestDto;
import fr.ephemere.shared.api.model.ProfileDto;
import fr.ephemere.shared.api.model.ProfileUpdateDto;
import fr.ephemere.shared.api.model.RegistrationDto;
import fr.ephemere.shared.api.model.SessionDto;
import fr.ephemere.shared.api.model.SessionOpeningDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

/** Identity endpoints of the contract: magic link, session, first sign-in and profile. */
@RestController
class IdentityController implements IdentityApi {

    private final RequestMagicLink requestMagicLink;
    private final UseMagicLink useMagicLink;
    private final RegisterAccount registerAccount;
    private final FindAccount findAccount;
    private final UpdateProfile updateProfile;
    private final HttpSessions sessions;
    private final AntiBotVerification antiBotVerification;

    IdentityController(RequestMagicLink requestMagicLink, UseMagicLink useMagicLink, RegisterAccount registerAccount,
            FindAccount findAccount, UpdateProfile updateProfile, HttpSessions sessions,
            AntiBotVerification antiBotVerification) {
        this.requestMagicLink = requestMagicLink;
        this.useMagicLink = useMagicLink;
        this.registerAccount = registerAccount;
        this.findAccount = findAccount;
        this.updateProfile = updateProfile;
        this.sessions = sessions;
        this.antiBotVerification = antiBotVerification;
    }

    @Override
    public ResponseEntity<Void> requestMagicLink(MagicLinkRequestDto request) {
        // First, before reading anything else: a missing or bad proof is a 403, never a 400 (ticket #96).
        antiBotVerification.verify(request.getAntiBotProof());
        requestMagicLink.request(new EmailAddress(request.getEmail()));
        return ResponseEntity.accepted().build();
    }

    @Override
    public ResponseEntity<SessionDto> openSession(SessionOpeningDto sessionOpening) {
        if (sessionOpening.getToken() == null) {
            throw new MissingSessionTokenException();
        }
        EmailAddress address = useMagicLink.use(new MagicLinkToken(sessionOpening.getToken()));
        sessions.signIn(address);
        return ResponseEntity.ok(sessionOf(address));
    }

    @Override
    public ResponseEntity<SessionDto> getSession() {
        return ResponseEntity.ok(sessionOf(sessions.signedInAddress()));
    }

    @Override
    public ResponseEntity<Void> closeSession() {
        sessions.signOut();
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<ProfileDto> register(RegistrationDto registration) {
        Account account = registerAccount.register(sessions.signedInAddress(), RegistrationMapping.form(registration));
        return ResponseEntity.status(HttpStatus.CREATED).body(RegistrationMapping.profile(account));
    }

    @Override
    public ResponseEntity<ProfileDto> getProfile() {
        return ResponseEntity.ok(RegistrationMapping.profile(findAccount.registered(sessions.signedInAddress())));
    }

    @Override
    public ResponseEntity<ProfileDto> updateProfile(ProfileUpdateDto profileUpdate) {
        Account updated = updateProfile.update(sessions.signedInAddress(),
                new ProfileUpdate(profileUpdate.getDepartment(), profileUpdate.getShowSexToInterlocutor()));
        return ResponseEntity.ok(RegistrationMapping.profile(updated));
    }

    private SessionDto sessionOf(EmailAddress address) {
        return new SessionDto(findAccount.byEmail(address).isPresent());
    }
}
