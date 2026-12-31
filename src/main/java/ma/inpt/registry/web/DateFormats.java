package ma.inpt.registry.web;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.i18n.LocaleContextHolder;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Format des dates selon la langue choisie par le client (Devoir 3).
 * <pre>
 *   sans langue choisie : 2026-12-27T14:05:09.123Z   et 1990-05-12   (ISO 8601, contrat du Devoir 1)
 *   francais (fr)       : 27/12/2026 14:05:09 UTC    et 12/05/1990
 *   anglais (en)        : 12/27/2026 02:05:09 PM UTC et 05/12/1990
 * </pre>
 * Les dates envoyees par le client (dateOfBirth, filtres publishedAfter...) restent en ISO 8601,
 * le seul format sans ambiguite (05/12 = 5 decembre en francais, 12 mai en anglais).
 */
public final class DateFormats {

    private static final DateTimeFormatter ISO =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'").withZone(ZoneOffset.UTC);
    private static final DateTimeFormatter FR_DATE_TIME =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss 'UTC'", Locale.FRENCH).withZone(ZoneOffset.UTC);
    private static final DateTimeFormatter EN_DATE_TIME =
            DateTimeFormatter.ofPattern("MM/dd/yyyy hh:mm:ss a 'UTC'", Locale.ENGLISH).withZone(ZoneOffset.UTC);
    private static final DateTimeFormatter FR_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.FRENCH);
    private static final DateTimeFormatter EN_DATE = DateTimeFormatter.ofPattern("MM/dd/yyyy", Locale.ENGLISH);

    private DateFormats() {
    }

    public static String dateTime(Instant instant) {
        if (instant == null) {
            return null;
        }
        Locale locale = chosenLocale();
        if (locale == null) {
            return ISO.format(instant);
        }
        return (Locale.FRENCH.getLanguage().equals(locale.getLanguage()) ? FR_DATE_TIME : EN_DATE_TIME).format(instant);
    }

    public static String date(LocalDate date) {
        if (date == null) {
            return null;
        }
        Locale locale = chosenLocale();
        if (locale == null) {
            return date.toString();
        }
        return (Locale.FRENCH.getLanguage().equals(locale.getLanguage()) ? FR_DATE : EN_DATE).format(date);
    }

    /** Langue choisie explicitement par le client, ou null (dates ISO). */
    public static Locale chosenLocale() {
        HttpServletRequest request = ApiVersion.request();
        if (request == null) {
            return null;
        }
        // getLocale() declenche la resolution de la langue (ApiLocaleResolver) si elle n'a pas encore eu lieu
        LocaleContextHolder.getLocale();
        Object chosen = request.getAttribute(ApiLocaleResolver.EXPLICIT_ATTR);
        return chosen instanceof Locale l ? l : null;
    }
}
