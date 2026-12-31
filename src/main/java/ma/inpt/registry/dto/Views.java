package ma.inpt.registry.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import tools.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import tools.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import tools.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

import java.util.List;
import java.util.Map;

/**
 * Representations renvoyees par l'API (formats du sujet du Devoir 1).
 * <p>
 * Devoir 3 : en v2, chaque ressource porte ses liens hypermedia dans {@code _links}
 * (absents en v1, qui garde exactement le contrat du Devoir 1). Les annotations Jackson XML
 * donnent des noms d'elements lisibles a la representation XML.
 */
public final class Views {

    private Views() {
    }

    /** List (v1) : {data, total, page, limit}. */
    @JacksonXmlRootElement(localName = "page")
    @Schema(description = "Liste paginee (v1) : {data, total, page, limit}")
    public record PageResponse<T>(
            @JacksonXmlElementWrapper(localName = "data") @JacksonXmlProperty(localName = "item") List<T> data,
            long total,
            int page,
            int limit,
            @JsonIgnore @Schema(hidden = true) long offset) {

        public PageResponse(List<T> data, long total, int page, int limit) {
            this(data, total, page, limit, (long) page * limit);
        }
    }

    /** List (v2) : {data, meta, _links} avec les liens de navigation entre les pages. */
    @JacksonXmlRootElement(localName = "page")
    @Schema(description = "Liste paginee (v2) : {data, meta, _links}")
    public record PageV2<T>(
            @JacksonXmlElementWrapper(localName = "data") @JacksonXmlProperty(localName = "item") List<T> data,
            Meta meta,
            @JsonProperty("_links") Map<String, Link> links) {
    }

    /** Informations de pagination de la v2. */
    public record Meta(long total, int page, int limit, long offset, int totalPages) {
    }

    /** Reponse des suppressions : {"id": "..."}. */
    @JacksonXmlRootElement(localName = "deleted")
    public record IdResponse(String id,
                             @JsonProperty("_links") @JsonInclude(JsonInclude.Include.NON_NULL)
                             Map<String, Link> links) {

        public IdResponse(String id) {
            this(id, null);
        }
    }

    @JacksonXmlRootElement(localName = "user")
    public record UserPreview(String id, String title, String firstName, String lastName, String picture,
                              @JsonProperty("_links") @JsonInclude(JsonInclude.Include.NON_NULL)
                              Map<String, Link> links) {
    }

    @JacksonXmlRootElement(localName = "user")
    public record UserFull(String id, String title, String firstName, String lastName, String picture,
                           String email, String organization, String dateOfBirth, String registerDate,
                           String phone, LocationDto location,
                           @JsonProperty("_links") @JsonInclude(JsonInclude.Include.NON_NULL)
                           Map<String, Link> links) {
    }

    @JacksonXmlRootElement(localName = "model")
    public record ModelPreview(String id, String name, String description, String framework, String version,
                               int downloads,
                               @JacksonXmlElementWrapper(localName = "tags") @JacksonXmlProperty(localName = "tag")
                               List<String> tags,
                               String publishDate, UserPreview owner,
                               @JsonProperty("_links") @JsonInclude(JsonInclude.Include.NON_NULL)
                               Map<String, Link> links) {
    }

    @JacksonXmlRootElement(localName = "model")
    public record ModelFull(String id, String name, String description, String framework, String version,
                            String artifactUrl, int downloads,
                            @JacksonXmlElementWrapper(localName = "tags") @JacksonXmlProperty(localName = "tag")
                            List<String> tags,
                            String publishDate, UserPreview owner,
                            @JsonProperty("_links") @JsonInclude(JsonInclude.Include.NON_NULL)
                            Map<String, Link> links) {
    }

    @JacksonXmlRootElement(localName = "evaluation")
    public record EvaluationView(String id, String metric, double value, String datasetName, String comment,
                                 UserPreview author, String model, String publishDate,
                                 @JsonProperty("_links") @JsonInclude(JsonInclude.Include.NON_NULL)
                                 Map<String, Link> links) {
    }

    /** Tag de la v2 : son nom, le nombre de modeles qui le portent et le lien vers ces modeles. */
    @JacksonXmlRootElement(localName = "tag")
    public record TagView(String name, long models,
                          @JsonProperty("_links") @JsonInclude(JsonInclude.Include.NON_NULL)
                          Map<String, Link> links) {
    }
}
