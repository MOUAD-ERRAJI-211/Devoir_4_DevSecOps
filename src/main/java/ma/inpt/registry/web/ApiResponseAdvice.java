package ma.inpt.registry.web;

import jakarta.servlet.http.HttpServletRequest;
import ma.inpt.registry.dto.Link;
import ma.inpt.registry.dto.Views.Meta;
import ma.inpt.registry.dto.Views.PageResponse;
import ma.inpt.registry.dto.Views.PageV2;
import org.springframework.core.MethodParameter;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpResponse;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Derniere etape avant l'ecriture de chaque reponse de l'API (Devoir 3).
 * <ul>
 *   <li><b>Cache</b> : GET reussi d'une methode annotee {@link CacheTtl} -> {@code Cache-Control: max-age=N,
 *       must-revalidate} + {@code Expires} ; l'ETag est ajoute par le filtre ShallowEtag et Last-Modified par
 *       les controleurs. {@code Vary} indique aux caches de quels en-tetes depend la reponse.
 *       Ecritures et erreurs : {@code Cache-Control: no-store}.</li>
 *   <li><b>Pagination</b> : en-tetes {@code X-Total-Count} et {@code Link} (RFC 8288 : first, prev, next, last).</li>
 *   <li><b>v2 / HATEOAS</b> : une liste devient {data, meta, _links} avec les liens de navigation.</li>
 *   <li><b>i18n</b> : {@code Content-Language} quand le client a choisi une langue.</li>
 * </ul>
 */
@RestControllerAdvice(basePackages = "ma.inpt.registry")
public class ApiResponseAdvice implements ResponseBodyAdvice<Object> {

    @Override
    public boolean supports(MethodParameter returnType, Class<? extends HttpMessageConverter<?>> converterType) {
        return returnType.getContainingClass().getPackageName().startsWith("ma.inpt.registry");
    }

    @Override
    public Object beforeBodyWrite(Object body, MethodParameter returnType, MediaType contentType,
                                  Class<? extends HttpMessageConverter<?>> converterType,
                                  ServerHttpRequest request, ServerHttpResponse response) {
        HttpHeaders headers = response.getHeaders();
        int status = response instanceof ServletServerHttpResponse s ? s.getServletResponse().getStatus() : 200;
        boolean get = HttpMethod.GET.equals(request.getMethod()) || HttpMethod.HEAD.equals(request.getMethod());

        Locale chosen = DateFormats.chosenLocale();
        if (chosen != null) {
            headers.set(HttpHeaders.CONTENT_LANGUAGE, chosen.getLanguage());
        }

        // ------------------------------------------------------------- cache
        CacheTtl ttl = returnType.getMethodAnnotation(CacheTtl.class);
        if (get && status < 300 && ttl != null) {
            headers.setCacheControl(CacheControl.maxAge(Duration.ofSeconds(ttl.value())).mustRevalidate().cachePublic());
            headers.setExpires(System.currentTimeMillis() + ttl.value() * 1000L);
            headers.setVary(List.of(HttpHeaders.ACCEPT, HttpHeaders.ACCEPT_LANGUAGE, ApiVersion.HEADER,
                    HttpHeaders.ACCEPT_ENCODING));
        } else if (!get || status >= 400) {
            headers.setCacheControl(CacheControl.noStore());
        }

        // ------------------------------------------------------------- listes
        if (body instanceof PageResponse<?> page) {
            int totalPages = page.limit() == 0 ? 0 : (int) Math.ceil((double) page.total() / page.limit());
            Map<String, Link> nav = navigation(page, totalPages);
            headers.set("X-Total-Count", String.valueOf(page.total()));
            headers.set(HttpHeaders.LINK, linkHeader(nav));
            if (ApiVersion.isV2()) {
                return new PageV2<>(page.data(),
                        new Meta(page.total(), page.page(), page.limit(), page.offset(), totalPages), nav);
            }
        }
        return body;
    }

    /**
     * Liens self / first / prev / next / last vers les pages voisines, en reprenant la requete du client
     * (memes filtres, meme tri). En v2 ils pointent vers /v2 ; dans l'en-tete Link d'une reponse v1 ils
     * gardent le prefixe utilise par le client.
     */
    private Map<String, Link> navigation(PageResponse<?> page, int totalPages) {
        HttpServletRequest req = ApiVersion.request();
        String prefix = ApiVersion.isV2() ? "/v2" : ApiVersion.prefix();
        String base = ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString()
                + prefix + ApiVersion.path();
        String query = req == null ? null : req.getQueryString();
        boolean offsetMode = req != null && req.getParameter("offset") != null;
        long last = Math.max(0, totalPages - 1);

        Links.Builder b = Links.map();
        b.put("self", new Link(url(base, query, offsetMode, page.offset(), page.page(), page.limit()), null, null, null));
        b.put("first", new Link(url(base, query, offsetMode, 0, 0, page.limit()), null, null, null));
        if (page.offset() > 0) {
            long prevOffset = Math.max(0, page.offset() - page.limit());
            b.put("prev", new Link(url(base, query, offsetMode, prevOffset, Math.max(0, page.page() - 1), page.limit()),
                    null, null, null));
        }
        if (page.offset() + page.limit() < page.total()) {
            b.put("next", new Link(url(base, query, offsetMode, page.offset() + page.limit(), page.page() + 1,
                    page.limit()), null, null, null));
        }
        b.put("last", new Link(url(base, query, offsetMode, last * page.limit(), (int) last, page.limit()),
                null, null, null));
        String path = ApiVersion.path();
        if (ApiVersion.isV2() && (path.equals("/models") || path.equals("/users") || path.equals("/evaluations"))) {
            String what = path.substring(1, path.length() - 1);
            b.put("create", Links.action(path, "POST", "link." + what + ".create"));
        }
        return b.build();
    }

    private static String url(String base, String query, boolean offsetMode, long offset, int page, int limit) {
        UriComponentsBuilder u = UriComponentsBuilder.fromUriString(base);
        if (query != null && !query.isBlank()) {
            u.query(query);
        }
        u.replaceQueryParam("limit", limit);
        if (offsetMode) {
            u.replaceQueryParam("page");
            u.replaceQueryParam("offset", offset);
        } else {
            u.replaceQueryParam("offset");
            u.replaceQueryParam("page", page);
        }
        return u.build(true).toUriString();
    }

    /** En-tete Link (RFC 8288) : <url>; rel="next", <url>; rel="last"... */
    private static String linkHeader(Map<String, Link> nav) {
        List<String> parts = new ArrayList<>();
        for (String rel : List.of("first", "prev", "next", "last")) {
            Link l = nav.get(rel);
            if (l != null) {
                parts.add("<" + l.href() + ">; rel=\"" + rel + "\"");
            }
        }
        return String.join(", ", parts);
    }
}
