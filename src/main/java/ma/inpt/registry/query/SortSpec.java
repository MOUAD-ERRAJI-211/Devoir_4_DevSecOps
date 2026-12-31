package ma.inpt.registry.query;

import ma.inpt.registry.error.ApiException;
import ma.inpt.registry.error.ErrorCode;
import org.springframework.data.domain.Sort;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Champs autorises pour le tri d'une ressource et tri par defaut.
 * Syntaxe acceptee : {@code -downloads,name}, {@code +name}, {@code downloads:desc}.
 * Un champ inconnu renvoie PARAMS_NOT_VALID avec la liste des champs autorises.
 */
public record SortSpec(Map<String, String> fields, Sort defaultSort) {

    public static final SortSpec MODELS = new SortSpec(map(
            "publishDate", "publishDate", "name", "name", "downloads", "downloads",
            "framework", "framework", "version", "version"),
            Sort.by(Sort.Direction.DESC, "publishDate"));

    public static final SortSpec USERS = new SortSpec(map(
            "registerDate", "registerDate", "firstName", "firstName", "lastName", "lastName",
            "organization", "organization", "dateOfBirth", "dateOfBirth"),
            Sort.by(Sort.Direction.DESC, "registerDate"));

    public static final SortSpec EVALUATIONS = new SortSpec(map(
            "publishDate", "publishDate", "value", "value", "metric", "metric", "datasetName", "datasetName"),
            Sort.by(Sort.Direction.DESC, "publishDate"));

    public Sort parse(String raw) {
        if (raw == null || raw.isBlank()) {
            return defaultSort;
        }
        List<Sort.Order> orders = new ArrayList<>();
        for (String token : raw.split(",")) {
            String t = token.trim();
            if (t.isEmpty()) {
                continue;
            }
            Sort.Direction direction = Sort.Direction.ASC;
            if (t.startsWith("-")) {
                direction = Sort.Direction.DESC;
                t = t.substring(1);
            } else if (t.startsWith("+")) {
                t = t.substring(1);
            } else if (t.contains(":")) {
                String dir = t.substring(t.indexOf(':') + 1).toLowerCase(Locale.ROOT);
                t = t.substring(0, t.indexOf(':'));
                if (dir.equals("desc")) {
                    direction = Sort.Direction.DESC;
                } else if (!dir.equals("asc")) {
                    throw invalid(token);
                }
            }
            String property = fields.get(t);
            if (property == null) {
                throw invalid(token);
            }
            orders.add(new Sort.Order(direction, property));
        }
        // le tri par defaut departage les egalites : l'ordre des pages reste stable
        for (Sort.Order o : defaultSort) {
            if (orders.stream().noneMatch(x -> x.getProperty().equals(o.getProperty()))) {
                orders.add(o);
            }
        }
        return Sort.by(orders);
    }

    private ApiException invalid(String token) {
        return new ApiException(ErrorCode.PARAMS_NOT_VALID, "detail.sort", token.trim(),
                String.join(", ", fields.keySet()));
    }

    private static Map<String, String> map(String... kv) {
        Map<String, String> m = new LinkedHashMap<>();
        for (int i = 0; i < kv.length; i += 2) {
            m.put(kv[i], kv[i + 1]);
        }
        return m;
    }
}
