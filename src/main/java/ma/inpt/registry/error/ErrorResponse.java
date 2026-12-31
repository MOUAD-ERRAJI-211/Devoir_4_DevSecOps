package ma.inpt.registry.error;

import com.fasterxml.jackson.annotation.JsonInclude;
import tools.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

/**
 * Format unique des erreurs :
 * {"error": "CODE", "message": "texte traduit", "detail": ...}.
 * "error" est stable (pour les programmes), "message" et "detail" sont dans la langue du client.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JacksonXmlRootElement(localName = "error")
public record ErrorResponse(String error, String message, Object detail) {
}
