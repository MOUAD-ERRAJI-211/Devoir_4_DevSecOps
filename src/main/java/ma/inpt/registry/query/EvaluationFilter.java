package ma.inpt.registry.query;

import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/** Filtres et recherche des listes d'evaluations (Devoir 3). */
public record EvaluationFilter(
        @Parameter(description = "Recherche dans le nom du jeu de donnees et le commentaire. Ex. : test")
        String q,
        @Parameter(description = "Une ou plusieurs metriques separees par des virgules (accuracy, f1, auc, rmse, mae). Ex. : accuracy,f1")
        String metric,
        @Parameter(description = "Valeur minimale. Ex. : 0.85")
        Double minValue,
        @Parameter(description = "Valeur maximale. Ex. : 1")
        Double maxValue,
        @Parameter(description = "Le nom du jeu de donnees contient ce texte. Ex. : Oxford")
        String dataset,
        @Parameter(description = "Id de l'auteur. Ex. : 65f1c2a9e4b0a1b2c3d4e5f6")
        String author,
        @Parameter(description = "Id du modele evalue. Ex. : 65f1c2a9e4b0a1b2c3d4e5f6")
        String model,
        @Parameter(description = "Publiees a partir de cette date (ISO 8601). Ex. : 2026-01-01")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate publishedAfter,
        @Parameter(description = "Publiees jusqu'a cette date (ISO 8601). Ex. : 2026-12-31")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate publishedBefore) {

    public static EvaluationFilter none() {
        return new EvaluationFilter(null, null, null, null, null, null, null, null, null);
    }
}
