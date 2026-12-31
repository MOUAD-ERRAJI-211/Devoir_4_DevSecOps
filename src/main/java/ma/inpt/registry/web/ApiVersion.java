package ma.inpt.registry.web;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * Version de l'API demandee par le client (Devoir 3).
 * <p>
 * Deux techniques, au choix du client :
 * <ol>
 *   <li>dans le chemin (URI) : {@code /v1/models}, {@code /v2/models} ;</li>
 *   <li>dans un en-tete HTTP : {@code API-Version: 2} sur {@code /models}.</li>
 * </ol>
 * Sans indication, c'est la v1 (contrat du Devoir 1) : les clients existants ne sont pas casses.
 */
public final class ApiVersion {

    public static final String HEADER = "API-Version";
    public static final int V1 = 1;
    public static final int V2 = 2;
    public static final int DEFAULT = V1;
    public static final int LATEST = V2;

    /** Attributs de requete poses par {@link ApiVersionFilter}. */
    static final String ATTR = ApiVersion.class.getName() + ".version";
    static final String PREFIX_ATTR = ApiVersion.class.getName() + ".prefix";
    static final String INVALID_ATTR = ApiVersion.class.getName() + ".invalid";
    static final String PATH_ATTR = ApiVersion.class.getName() + ".path";

    private ApiVersion() {
    }

    /** Version de la requete en cours (v1 hors requete HTTP, par exemple pour GraphQL). */
    public static int current() {
        HttpServletRequest request = request();
        if (request == null) {
            return DEFAULT;
        }
        Object v = request.getAttribute(ATTR);
        return v instanceof Integer i ? i : DEFAULT;
    }

    public static boolean isV2() {
        return current() >= V2;
    }

    /** Prefixe de version utilise par le client dans l'URL ("/v1", "/v2" ou "" s'il a utilise l'en-tete). */
    public static String prefix() {
        HttpServletRequest request = request();
        Object p = request == null ? null : request.getAttribute(PREFIX_ATTR);
        return p instanceof String s ? s : "";
    }

    /** Chemin de la ressource sans le prefixe de version (ex. "/models"). */
    public static String path() {
        HttpServletRequest request = request();
        if (request == null) {
            return "/";
        }
        Object p = request.getAttribute(PATH_ATTR);
        return p instanceof String s ? s : request.getRequestURI().substring(request.getContextPath().length());
    }

    static HttpServletRequest request() {
        RequestAttributes attrs = RequestContextHolder.getRequestAttributes();
        return attrs instanceof ServletRequestAttributes s ? s.getRequest() : null;
    }
}
