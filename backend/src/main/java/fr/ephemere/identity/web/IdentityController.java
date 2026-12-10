package fr.ephemere.identity.web;

import fr.ephemere.identity.application.RequestMagicLink;
import fr.ephemere.identity.domain.EmailAddress;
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
 * until their ticket implements them: #52 to #55.
 */
@RestController
class IdentityController implements IdentityApi {

    private final RequestMagicLink requestMagicLink;

    IdentityController(RequestMagicLink requestMagicLink) {
        this.requestMagicLink = requestMagicLink;
    }

    @Override
    public ResponseEntity<Void> requestMagicLink(MagicLinkRequestDto request) {
        requestMagicLink.request(new EmailAddress(request.getEmail()));
        return ResponseEntity.accepted().build();
    }

    @Override
    public ResponseEntity<SessionDto> openSession(SessionOpeningDto sessionOpening) {
        throw notImplementedYet();
    }

    @Override
    public ResponseEntity<SessionDto> getSession() {
        throw notImplementedYet();
    }

    @Override
    public ResponseEntity<Void> closeSession() {
        throw notImplementedYet();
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

    private static ErrorResponseException notImplementedYet() {
        return new ErrorResponseException(HttpStatus.NOT_IMPLEMENTED);
    }
}
