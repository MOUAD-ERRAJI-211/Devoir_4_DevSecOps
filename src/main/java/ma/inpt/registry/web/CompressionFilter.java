package ma.inpt.registry.web;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.zip.DeflaterOutputStream;
import java.util.zip.GZIPOutputStream;

/**
 * Compression des reponses GET (Devoir 3) avec deux algorithmes : gzip et deflate.
 * <p>
 * Le client exprime ses preferences dans {@code Accept-Encoding} avec des coefficients q,
 * par exemple {@code Accept-Encoding: gzip;q=0.5, deflate;q=1.0} : l'algorithme accepte qui a le plus
 * grand q est choisi (a egalite, gzip). {@code q=0} interdit un algorithme ; {@code *} designe tous
 * les autres. Sans Accept-Encoding, ou si rien n'est acceptable, la reponse n'est pas compressee.
 * Les petites reponses (moins de 256 octets) ne sont pas compressees : le gain serait nul.
 */
public class CompressionFilter extends OncePerRequestFilter {

    /** Algorithmes proposes, dans l'ordre de preference du serveur (pour departager les egalites). */
    static final List<String> SUPPORTED = List.of("gzip", "deflate");
    static final int MIN_SIZE = 256;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        return !"GET".equals(request.getMethod())
                || request.getHeader(HttpHeaders.UPGRADE) != null
                || path.startsWith("/graphql");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        response.addHeader(HttpHeaders.VARY, HttpHeaders.ACCEPT_ENCODING);
        String encoding = choose(request.getHeader(HttpHeaders.ACCEPT_ENCODING));
        if (encoding == null) {
            chain.doFilter(request, response);
            return;
        }
        ContentCachingResponseWrapper wrapper = new ContentCachingResponseWrapper(response);
        chain.doFilter(request, wrapper);

        byte[] body = wrapper.getContentAsByteArray();
        int status = wrapper.getStatus();
        if (body.length < MIN_SIZE || status == 204 || status == 304
                || response.getHeader(HttpHeaders.CONTENT_ENCODING) != null
                || !isCompressible(wrapper.getContentType())) {
            wrapper.copyBodyToResponse();
            return;
        }
        byte[] compressed = compress(body, encoding);
        response.setHeader(HttpHeaders.CONTENT_ENCODING, encoding);
        response.setContentLength(compressed.length);
        response.getOutputStream().write(compressed);
    }

    /**
     * Choisit l'algorithme a partir de l'en-tete Accept-Encoding (coefficients q).
     * Renvoie null si la reponse doit rester non compressee.
     */
    static String choose(String acceptEncoding) {
        if (acceptEncoding == null || acceptEncoding.isBlank()) {
            return null;
        }
        Map<String, Double> q = new LinkedHashMap<>();
        for (String part : acceptEncoding.split(",")) {
            String[] items = part.trim().split(";");
            String coding = items[0].trim().toLowerCase(Locale.ROOT);
            if (coding.isEmpty()) {
                continue;
            }
            double weight = 1.0;
            for (int i = 1; i < items.length; i++) {
                String param = items[i].trim();
                if (param.startsWith("q=")) {
                    try {
                        weight = Double.parseDouble(param.substring(2));
                    } catch (NumberFormatException e) {
                        weight = 0;
                    }
                }
            }
            q.put("x-gzip".equals(coding) ? "gzip" : coding, weight);
        }
        String best = null;
        double bestQ = 0;
        for (String coding : SUPPORTED) {
            double weight = q.getOrDefault(coding, q.getOrDefault("*", 0.0));
            if (weight > bestQ) {
                best = coding;
                bestQ = weight;
            }
        }
        return best;
    }

    static byte[] compress(byte[] body, String encoding) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream(body.length / 3 + 64);
        try (OutputStream out = "gzip".equals(encoding) ? new GZIPOutputStream(bytes) : new DeflaterOutputStream(bytes)) {
            out.write(body);
        }
        return bytes.toByteArray();
    }

    private static boolean isCompressible(String contentType) {
        if (contentType == null) {
            return false;
        }
        String ct = contentType.toLowerCase(Locale.ROOT);
        return ct.startsWith("text/") || ct.contains("json") || ct.contains("xml") || ct.contains("javascript");
    }
}
