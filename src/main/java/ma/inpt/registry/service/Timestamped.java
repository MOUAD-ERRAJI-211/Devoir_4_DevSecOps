package ma.inpt.registry.service;

import java.time.Instant;

/** Une representation et la date de derniere modification de la ressource (en-tete Last-Modified). */
public record Timestamped<T>(T body, Instant lastModified) {
}
