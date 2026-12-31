package ma.inpt.registry.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.LocaleResolver;

import java.util.List;
import java.util.Locale;

/**
 * Langue de l'API (Devoir 3, internationalisation) : francais ou anglais.
 * <ol>
 *   <li>parametre {@code ?lang=fr} ou {@code ?lang=en} (prioritaire, pratique dans un navigateur) ;</li>
 *   <li>sinon l'en-tete {@code Accept-Language}, coefficients q compris
 *       (ex. {@code Accept-Language: de;q=1, fr;q=0.8, en;q=0.5} -> francais) ;</li>
 *   <li>sinon l'anglais, langue par defaut.</li>
 * </ol>
 * Quand le client a choisi une langue prise en charge, la requete est marquee : les dates sont alors
 * formatees dans cette langue ({@link DateFormats}). Sans choix, elles restent au format ISO 8601.
 */
public class ApiLocaleResolver implements LocaleResolver {

    public static final List<Locale> SUPPORTED = List.of(Locale.ENGLISH, Locale.FRENCH);
    static final String EXPLICIT_ATTR = ApiLocaleResolver.class.getName() + ".explicit";

    @Override
    public Locale resolveLocale(HttpServletRequest request) {
        Locale chosen = null;
        String lang = request.getParameter("lang");
        if (lang != null && !lang.isBlank()) {
            chosen = lookup(lang.trim());
        }
        if (chosen == null) {
            String header = request.getHeader("Accept-Language");
            if (header != null && !header.isBlank()) {
                chosen = lookup(header);
            }
        }
        if (chosen == null) {
            return Locale.ENGLISH;
        }
        request.setAttribute(EXPLICIT_ATTR, chosen);
        return chosen;
    }

    /** Meilleure langue prise en charge pour une liste de preferences (RFC 4647, coefficients q). */
    static Locale lookup(String ranges) {
        try {
            return Locale.lookup(Locale.LanguageRange.parse(ranges), SUPPORTED);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    @Override
    public void setLocale(HttpServletRequest request, HttpServletResponse response, Locale locale) {
        throw new UnsupportedOperationException("La langue est choisie par le client (lang, Accept-Language)");
    }
}
