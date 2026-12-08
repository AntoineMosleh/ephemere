package fr.ephemere.shared.web;

import fr.ephemere.shared.api.SystemApi;
import fr.ephemere.shared.api.model.VersionResponseDto;
import org.springframework.boot.info.BuildProperties;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
class VersionController implements SystemApi {

    private final BuildProperties buildProperties;

    VersionController(BuildProperties buildProperties) {
        this.buildProperties = buildProperties;
    }

    @Override
    public ResponseEntity<VersionResponseDto> getVersion() {
        return ResponseEntity.ok(new VersionResponseDto(buildProperties.getVersion()));
    }
}
