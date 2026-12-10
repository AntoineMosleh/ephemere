package fr.ephemere.identity.web;

import fr.ephemere.identity.application.RequestMagicLink;
import fr.ephemere.identity.application.UseMagicLink;
import fr.ephemere.identity.domain.EmailAddress;
import fr.ephemere.identity.domain.MagicLinkToken;
import fr.ephemere.shared.api.IdentityApi;
import fr.ephemere.shared.api.model.MagicLinkRequestDto;
import fr.ephemere.shared.api.model.ProfileDto;
import fr.ephemere.shared.api.model.ProfileUpdateDto;
import fr.ephemere.shared.api.model.RegistrationDto;
import fr.ephemere.shared.api.model.SessionDto;
import fr.ephemere.shared.api.model.SessionOpeningDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.ErrorResponseException;
import org.springframework.web.bind.annotation.RestController;

/**
 * Identity endpoints of the contract. Operations of later tickets answer 501 (Problem Details)
 * until their ticket implements them: #54 and #55.
 */
@RestController
class IdentityController implements IdentityApi {

    private final RequestMagicLink requestMagicLink;
    private final UseMagicLink useMagicLink;
    private final HttpSessions sessions;

    IdentityController(RequestMagicLink requestMagicLink, UseMagicLink useMagicLink, HttpSessions sessions) {
        this.requestMagicLink = requestMagicLink;
        this.useMagicLink = useMagicLink;
        this.sessions = sessions;
    }

    @Override
    public ResponseEntity<Void> requestMagicLink(MagicLinkRequestDto request) {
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
        return ResponseEntity.ok(currentSession());
    }

    @Override
    public ResponseEntity<SessionDto> getSession() {
        return ResponseEntity.ok(currentSession());
    }

    @Override
    public ResponseEntity<Void> closeSession() {
        sessions.signOut();
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<ProfileDto> register(RegistrationDto registration) {
        throw notImplementedYet();
    }

    @Override
    public ResponseEntity<ProfileDto> getProfile() {
        throw notImplementedYet();
    }

    @Override
    public ResponseEntity<ProfileDto> updateProfile(ProfileUpdateDto profileUpdate) {
        throw notImplementedYet();
    }

    /** The first sign-in journey arrives with ticket #54: until then, it is never completed. */
    private static SessionDto currentSession() {
        return new SessionDto(false);
    }

    private static ErrorResponseException notImplementedYet() {
        return new ErrorResponseException(HttpStatus.NOT_IMPLEMENTED);
    }
}
