package ma.inpt.registry.query;

import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/** Filtres et recherche des listes de modeles (Devoir 3). Tous les criteres se combinent (ET). */
public record ModelFilter(
        @Parameter(description = "Recherche dans le nom et la description (insensible a la casse ; "
                + "plusieurs mots = tous doivent apparaitre). Ex. : classification")
        String q,
        @Parameter(description = "Un ou plusieurs frameworks separes par des virgules "
                + "(pytorch, tensorflow, sklearn, xgboost, other). Ex. : pytorch,sklearn")
        String framework,
        @Parameter(description = "Un ou plusieurs tags separes par des virgules (au moins un des tags). Ex. : nlp,vision")
        String tag,
        @Parameter(description = "Id du proprietaire. Ex. : 65f1c2a9e4b0a1b2c3d4e5f6")
        String owner,
        @Parameter(description = "Nombre minimal de telechargements. Ex. : 100")
        Integer minDownloads,
        @Parameter(description = "Nombre maximal de telechargements. Ex. : 5000")
        Integer maxDownloads,
        @Parameter(description = "Publies a partir de cette date (ISO 8601, incluse). Ex. : 2026-01-01")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate publishedAfter,
        @Parameter(description = "Publies jusqu'a cette date (ISO 8601, incluse). Ex. : 2026-12-31")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate publishedBefore,
        @Parameter(description = "Filtre par metrique : modeles ayant une evaluation de cette metrique "
                + "(accuracy, f1, auc, rmse, mae), a combiner avec minScore / maxScore. Ex. : accuracy")
        String metric,
        @Parameter(description = "Valeur minimale de la metrique (avec metric). Ex. : 0.9")
        Double minScore,
        @Parameter(description = "Valeur maximale de la metrique (avec metric), utile pour rmse / mae. Ex. : 0.5")
        Double maxScore) {

    public static ModelFilter none() {
        return new ModelFilter(null, null, null, null, null, null, null, null, null, null, null);
    }
}
