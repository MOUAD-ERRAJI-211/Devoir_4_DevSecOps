package ma.inpt.registry.query;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import ma.inpt.registry.error.ApiException;
import ma.inpt.registry.error.ErrorCode;
import ma.inpt.registry.model.Evaluation;
import ma.inpt.registry.model.Ids;
import ma.inpt.registry.model.MlModel;
import ma.inpt.registry.model.User;
import org.springframework.data.jpa.domain.Specification;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * Traduit les filtres et la recherche (Devoir 3) en requetes JPA (Criteria API, Specification).
 * Les valeurs sont verifiees avant la requete : une valeur invalide renvoie PARAMS_NOT_VALID.
 * Tout passe par des parametres de requete prepares : pas d'injection SQL possible.
 */
public final class Specs {

    public static final List<String> FRAMEWORKS = List.of("pytorch", "tensorflow", "sklearn", "xgboost", "other");
    public static final List<String> METRICS = List.of("accuracy", "f1", "auc", "rmse", "mae");
    public static final List<String> TITLES = List.of("mr", "miss", "dr");

    private Specs() {
    }

    /**
     * Modeles. {@code fixedOwner} et {@code fixedTag} viennent du chemin
     * (/users/{id}/models, /tags/{tag}/models), null sinon.
     */
    public static Specification<MlModel> models(ModelFilter f, String fixedOwner, String fixedTag) {
        ModelFilter filter = f == null ? ModelFilter.none() : f;
        List<String> words = words(filter.q());
        List<String> frameworks = values(filter.framework(), FRAMEWORKS, "framework");
        List<String> tags = new ArrayList<>(values(filter.tag(), null, "tag"));
        String owner = id(filter.owner(), "owner");
        String metric = one(filter.metric(), METRICS, "metric");
        Instant after = startOf(filter.publishedAfter());
        Instant before = endOf(filter.publishedBefore());
        Integer minDownloads = filter.minDownloads();
        Integer maxDownloads = filter.maxDownloads();
        Double minScore = filter.minScore();
        Double maxScore = filter.maxScore();

        return (root, query, cb) -> {
            List<Predicate> p = new ArrayList<>();
            for (String w : words) {
                p.add(cb.or(like(cb, root.get("name"), w), like(cb, root.get("description"), w)));
            }
            if (!frameworks.isEmpty()) {
                p.add(root.get("framework").in(frameworks));
            }
            if (!tags.isEmpty()) {
                Join<MlModel, String> t = root.join("tags");
                p.add(t.in(tags));
                query.distinct(true);
            }
            if (fixedTag != null) {
                Join<MlModel, String> t = root.join("tags");
                p.add(cb.equal(t, fixedTag));
            }
            if (owner != null) {
                p.add(cb.equal(root.get("owner").get("id"), owner));
            }
            if (fixedOwner != null) {
                p.add(cb.equal(root.get("owner").get("id"), fixedOwner));
            }
            if (minDownloads != null) {
                p.add(cb.ge(root.get("downloads"), minDownloads));
            }
            if (maxDownloads != null) {
                p.add(cb.le(root.get("downloads"), maxDownloads));
            }
            if (after != null) {
                p.add(cb.greaterThanOrEqualTo(root.get("publishDate"), after));
            }
            if (before != null) {
                p.add(cb.lessThan(root.get("publishDate"), before));
            }
            if (metric != null || minScore != null || maxScore != null) {
                // il existe une evaluation de ce modele (pour cette metrique) dans l'intervalle demande
                Subquery<String> sq = query.subquery(String.class);
                Root<Evaluation> e = sq.from(Evaluation.class);
                List<Predicate> ep = new ArrayList<>();
                ep.add(cb.equal(e.get("model"), root));
                if (metric != null) {
                    ep.add(cb.equal(e.get("metric"), metric));
                }
                if (minScore != null) {
                    ep.add(cb.ge(e.get("value"), minScore));
                }
                if (maxScore != null) {
                    ep.add(cb.le(e.get("value"), maxScore));
                }
                sq.select(e.get("id")).where(ep.toArray(Predicate[]::new));
                p.add(cb.exists(sq));
            }
            return cb.and(p.toArray(Predicate[]::new));
        };
    }

    public static Specification<User> users(UserFilter f) {
        UserFilter filter = f == null ? UserFilter.none() : f;
        List<String> words = words(filter.q());
        List<String> titles = values(filter.title(), TITLES, "title");
        String organization = lower(filter.organization());
        String country = lower(filter.country());
        Instant after = startOf(filter.registeredAfter());
        Instant before = endOf(filter.registeredBefore());

        return (root, query, cb) -> {
            List<Predicate> p = new ArrayList<>();
            for (String w : words) {
                p.add(cb.or(like(cb, root.get("firstName"), w), like(cb, root.get("lastName"), w),
                        like(cb, root.get("email"), w), like(cb, root.get("organization"), w)));
            }
            if (!titles.isEmpty()) {
                p.add(root.get("title").in(titles));
            }
            if (organization != null) {
                p.add(like(cb, root.get("organization"), organization));
            }
            if (country != null) {
                p.add(cb.equal(cb.lower(root.get("location").get("country")), country));
            }
            if (after != null) {
                p.add(cb.greaterThanOrEqualTo(root.get("registerDate"), after));
            }
            if (before != null) {
                p.add(cb.lessThan(root.get("registerDate"), before));
            }
            return cb.and(p.toArray(Predicate[]::new));
        };
    }

    /** Evaluations. {@code fixedModel} et {@code fixedAuthor} viennent du chemin, null sinon. */
    public static Specification<Evaluation> evaluations(EvaluationFilter f, String fixedModel, String fixedAuthor) {
        EvaluationFilter filter = f == null ? EvaluationFilter.none() : f;
        List<String> words = words(filter.q());
        List<String> metrics = values(filter.metric(), METRICS, "metric");
        String dataset = lower(filter.dataset());
        String author = id(filter.author(), "author");
        String model = id(filter.model(), "model");
        Instant after = startOf(filter.publishedAfter());
        Instant before = endOf(filter.publishedBefore());
        Double min = filter.minValue();
        Double max = filter.maxValue();

        return (root, query, cb) -> {
            List<Predicate> p = new ArrayList<>();
            for (String w : words) {
                p.add(cb.or(like(cb, root.get("datasetName"), w), like(cb, root.get("comment"), w)));
            }
            if (!metrics.isEmpty()) {
                p.add(root.get("metric").in(metrics));
            }
            if (min != null) {
                p.add(cb.ge(root.get("value"), min));
            }
            if (max != null) {
                p.add(cb.le(root.get("value"), max));
            }
            if (dataset != null) {
                p.add(like(cb, root.get("datasetName"), dataset));
            }
            if (author != null) {
                p.add(cb.equal(root.get("author").get("id"), author));
            }
            if (fixedAuthor != null) {
                p.add(cb.equal(root.get("author").get("id"), fixedAuthor));
            }
            if (model != null) {
                p.add(cb.equal(root.get("model").get("id"), model));
            }
            if (fixedModel != null) {
                p.add(cb.equal(root.get("model").get("id"), fixedModel));
            }
            if (after != null) {
                p.add(cb.greaterThanOrEqualTo(root.get("publishDate"), after));
            }
            if (before != null) {
                p.add(cb.lessThan(root.get("publishDate"), before));
            }
            return cb.and(p.toArray(Predicate[]::new));
        };
    }

    // ------------------------------------------------------------------ outils

    private static Predicate like(CriteriaBuilder cb, Expression<String> field, String lowerWord) {
        return cb.like(cb.lower(field), "%" + escape(lowerWord) + "%", '\\');
    }

    /** Les caracteres % et _ saisis par le client sont cherches tels quels. */
    private static String escape(String s) {
        return s.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }

    static List<String> words(String q) {
        if (q == null || q.isBlank()) {
            return List.of();
        }
        return Arrays.stream(q.trim().toLowerCase(Locale.ROOT).split("\\s+")).filter(w -> !w.isEmpty()).toList();
    }

    /** Liste de valeurs separees par des virgules ; si {@code allowed} est fourni, chaque valeur doit en faire partie. */
    static List<String> values(String raw, List<String> allowed, String name) {
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        List<String> out = new ArrayList<>();
        for (String v : raw.split(",")) {
            String t = v.trim().toLowerCase(Locale.ROOT);
            if (t.isEmpty()) {
                continue;
            }
            if (allowed != null && !allowed.contains(t)) {
                throw new ApiException(ErrorCode.PARAMS_NOT_VALID, "detail.filter.value", name, t,
                        String.join(", ", allowed));
            }
            out.add(t);
        }
        return out;
    }

    private static String one(String raw, List<String> allowed, String name) {
        List<String> v = values(raw, allowed, name);
        if (v.size() > 1) {
            throw new ApiException(ErrorCode.PARAMS_NOT_VALID, "detail.filter.value", name, raw,
                    String.join(", ", allowed));
        }
        return v.isEmpty() ? null : v.get(0);
    }

    private static String id(String raw, String name) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String t = raw.trim();
        if (!Ids.isValid(t)) {
            throw new ApiException(ErrorCode.PARAMS_NOT_VALID, "detail.id.invalid", t);
        }
        return t;
    }

    private static String lower(String raw) {
        return raw == null || raw.isBlank() ? null : raw.trim().toLowerCase(Locale.ROOT);
    }

    private static Instant startOf(LocalDate d) {
        return d == null ? null : d.atStartOfDay(ZoneOffset.UTC).toInstant();
    }

    /** Borne exclusive : le lendemain a minuit, pour inclure toute la journee demandee. */
    private static Instant endOf(LocalDate d) {
        return d == null ? null : d.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant();
    }
}
