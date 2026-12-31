package ma.inpt.registry.web;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Duree pendant laquelle un client ou un cache intermediaire peut reutiliser la reponse GET
 * sans redemander au serveur (Cache-Control: max-age, Expires). Voir {@code ApiResponseAdvice}.
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface CacheTtl {

    /** Duree en secondes. */
    int value();
}
