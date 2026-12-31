package ma.inpt.registry.web;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Determine la version de l'API (Devoir 3, versionnage avec deux techniques).
 * <ul>
 *   <li><b>URI</b> : {@code /v2/models} -> la requete est transmise a {@code /models} en version 2 ;</li>
 *   <li><b>en-tete</b> : {@code API-Version: 2} sur {@code /models}.</li>
 * </ul>
 * La version de l'URI est prioritaire sur l'en-tete. La version retenue est renvoyee dans l'en-tete
 * de reponse {@code API-Version}. Une version inconnue dans l'en-tete est signalee plus loin par
 * {@code ApiVersionInterceptor} (reponse 400 PARAMS_NOT_VALID, traduite).
 */
public class ApiVersionFilter extends OncePerRequestFilter {

    /** /v1, /v2, /v1/..., /v2/... (pas /v3/api-docs : seules les versions 1 et 2 existent). */
    private static final Pattern VERSIONED = Pattern.compile("^/v([12])(/.*)?$");

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        return path.startsWith("/graphql") || path.startsWith("/graphiql");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        HttpServletRequest effective = request;
        int version;
        Matcher m = VERSIONED.matcher(path);
        if (m.matches()) {
            // Technique 1 : version dans le chemin
            version = Integer.parseInt(m.group(1));
            String rest = m.group(2) == null ? "/" : m.group(2);
            request.setAttribute(ApiVersion.PREFIX_ATTR, "/v" + version);
            request.setAttribute(ApiVersion.PATH_ATTR, rest);
            effective = new StrippedPathRequest(request, rest);
        } else {
            // Technique 2 : version dans l'en-tete API-Version (v1 par defaut)
            request.setAttribute(ApiVersion.PATH_ATTR, path);
            String header = request.getHeader(ApiVersion.HEADER);
            if (header == null || header.isBlank()) {
                version = ApiVersion.DEFAULT;
            } else if (header.trim().matches("[12]")) {
                version = Integer.parseInt(header.trim());
            } else {
                version = ApiVersion.DEFAULT;
                request.setAttribute(ApiVersion.INVALID_ATTR, header.trim());
            }
        }
        request.setAttribute(ApiVersion.ATTR, version);
        response.setHeader(ApiVersion.HEADER, String.valueOf(version));
        chain.doFilter(effective, response);
    }

    /** La meme requete, vue sans son prefixe /v1 ou /v2 par Spring MVC. */
    static final class StrippedPathRequest extends HttpServletRequestWrapper {

        private final String path;

        StrippedPathRequest(HttpServletRequest request, String path) {
            super(request);
            this.path = path;
        }

        @Override
        public String getRequestURI() {
            return getContextPath() + path;
        }

        @Override
        public String getServletPath() {
            return path;
        }

        @Override
        public String getPathInfo() {
            return null;
        }

        @Override
        public StringBuffer getRequestURL() {
            StringBuffer url = new StringBuffer();
            url.append(getScheme()).append("://").append(getServerName());
            int port = getServerPort();
            if (!(("http".equals(getScheme()) && port == 80) || ("https".equals(getScheme()) && port == 443))) {
                url.append(':').append(port);
            }
            return url.append(getRequestURI());
        }
    }
}
