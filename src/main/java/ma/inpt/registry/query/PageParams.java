package ma.inpt.registry.query;

import io.swagger.v3.oas.annotations.Parameter;

/**
 * Parametres communs de pagination et de tri des listes (Devoir 3).
 * <ul>
 *   <li>pagination par page : {@code ?page=1&limit=5} (page 0 = premiere page) ;</li>
 *   <li>pagination par decalage : {@code ?offset=7&limit=5} (elements 8 a 12) ;</li>
 *   <li>tri multi-criteres : {@code ?sort=-downloads,name} ({@code -} = decroissant) ou {@code ?sort=downloads:desc}.</li>
 * </ul>
 */
public record PageParams(
        @Parameter(description = "Numero de page (0 = premiere page). Incompatible avec offset. Ex. : 0")
        Integer page,
        @Parameter(description = "Decalage : nombre d'elements a sauter (pagination par decalage). Incompatible avec page. Ex. : 5")
        Integer offset,
        @Parameter(description = "Nombre d'elements par page, entre 5 et 50 (20 par defaut). Ex. : 5")
        Integer limit,
        @Parameter(description = "Tri : champs separes par des virgules, prefixe - pour un ordre decroissant "
                + "(ex. -downloads,name) ou suffixe :asc / :desc (ex. downloads:desc). Ex. : -downloads,name")
        String sort) {
}
