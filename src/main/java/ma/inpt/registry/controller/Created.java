package ma.inpt.registry.controller;

import ma.inpt.registry.web.ApiVersion;
import org.springframework.http.ResponseEntity;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

/** Reponse 201 Created avec l'adresse de la nouvelle ressource dans l'en-tete Location. */
final class Created {

    private Created() {
    }

    static <T> ResponseEntity<T> at(String path, T body) {
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path(ApiVersion.prefix() + path).build().toUri();
        return ResponseEntity.created(location).body(body);
    }
}
