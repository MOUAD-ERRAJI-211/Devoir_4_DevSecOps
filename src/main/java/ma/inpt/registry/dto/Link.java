package ma.inpt.registry.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Lien hypermedia (HATEOAS) : adresse, verbe HTTP a utiliser (GET si absent),
 * titre traduit et indicateur de gabarit RFC 6570.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Lien hypermedia (v2)")
public record Link(
        @Schema(example = "http://localhost:8080/v2/models/65f1c2a9e4b0a1b2c3d4e5f6") String href,
        @Schema(example = "PATCH", description = "Verbe HTTP ; GET si absent") String method,
        @Schema(example = "Modifier ce modele") String title,
        @Schema(description = "true si href est un gabarit RFC 6570 ({?q,page})") Boolean templated) {
}
