package ma.inpt.registry.web;

import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

/**
 * Acces aux textes traduits (messages.properties, messages_fr.properties) depuis le code
 * qui n'est pas un bean Spring (Mapper, liens HATEOAS, convertisseur CSV).
 */
@Component
public class Messages {

    private static MessageSource source;

    public Messages(MessageSource messageSource) {
        Messages.source = messageSource;
    }

    /** Texte de la cle dans la langue de la requete ; la cle elle-meme si elle n'existe pas. */
    public static String text(String key, Object... args) {
        if (source == null) {
            return key;
        }
        return source.getMessage(key, args, key, LocaleContextHolder.getLocale());
    }

    /** Texte de la cle, ou {@code fallback} si la cle n'existe pas. */
    public static String textOr(String key, String fallback) {
        if (source == null) {
            return fallback;
        }
        return source.getMessage(key, null, fallback, LocaleContextHolder.getLocale());
    }
}
