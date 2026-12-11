package fr.ephemere.identity.web;

import fr.ephemere.identity.application.IssueAntiBotChallenge;
import fr.ephemere.identity.domain.AntiBotChallenge;
import fr.ephemere.shared.api.AntiBotApi;
import fr.ephemere.shared.api.model.AntiBotChallengeDto;
import jakarta.servlet.http.HttpServletRequest;
import java.time.ZoneOffset;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

/**
 * Serves anti-bot challenges (ticket #96). The client address comes from the web server, which trusts the
 * X-Forwarded-For header of the internal proxy only (Caddy); it is used as a rate limit key and never stored.
 */
@RestController
class AntiBotController implements AntiBotApi {

    private final IssueAntiBotChallenge issueAntiBotChallenge;
    private final HttpServletRequest request;

    AntiBotController(IssueAntiBotChallenge issueAntiBotChallenge, HttpServletRequest request) {
        this.issueAntiBotChallenge = issueAntiBotChallenge;
        this.request = request;
    }

    @Override
    public ResponseEntity<AntiBotChallengeDto> getAntiBotChallenge() {
        AntiBotChallenge challenge = issueAntiBotChallenge.issue(request.getRemoteAddr());
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(new AntiBotChallengeDto(challenge.content(), challenge.expiresAt().atOffset(ZoneOffset.UTC)));
    }
}
