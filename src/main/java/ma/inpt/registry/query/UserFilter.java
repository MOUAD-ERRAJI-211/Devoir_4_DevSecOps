package ma.inpt.registry.query;

import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/** Filtres et recherche de la liste des utilisateurs (Devoir 3). */
public record UserFilter(
        @Parameter(description = "Recherche dans le prenom, le nom, l'email et l'organisation. Ex. : salma")
        String q,
        @Parameter(description = "Une ou plusieurs civilites separees par des virgules (mr, miss, dr). Ex. : dr,miss")
        String title,
        @Parameter(description = "L'organisation contient ce texte. Ex. : INPT")
        String organization,
        @Parameter(description = "Pays (champ location.country, insensible a la casse). Ex. : Maroc")
        String country,
        @Parameter(description = "Inscrits a partir de cette date (ISO 8601). Ex. : 2026-01-01")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate registeredAfter,
        @Parameter(description = "Inscrits jusqu'a cette date (ISO 8601). Ex. : 2026-12-31")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate registeredBefore) {

    public static UserFilter none() {
        return new UserFilter(null, null, null, null, null, null);
    }
}
