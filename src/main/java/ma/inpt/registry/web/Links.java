package ma.inpt.registry.web;

import ma.inpt.registry.dto.Link;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Construction des liens hypermedia (HATEOAS, niveau 3 de Richardson) de la v2.
 * Les liens sont absolus et pointent toujours vers /v2 : un client peut naviguer dans l'API
 * en suivant les liens, sans construire lui-meme les URL.
 */
public final class Links {

    private Links() {
    }

    /** Racine de la v2, ex. http://localhost:8080/v2 (ou l'adresse par laquelle le client est venu). */
    public static String base() {
        if (ApiVersion.request() == null) {
            return "/v2";
        }
        return ServletUriComponentsBuilder.fromCurrentContextPath().path("/v2").build().toUriString();
    }

    public static Link get(String path) {
        return new Link(base() + path, null, null, null);
    }

    /** Lien vers une action (verbe HTTP autre que GET) avec un titre traduit. */
    public static Link action(String path, String method, String titleKey) {
        return new Link(base() + path, method, Messages.text(titleKey), null);
    }

    /** Lien gabarit (RFC 6570), ex. /v2/models{?q,framework,sort,page,limit}. */
    public static Link template(String pathTemplate, String titleKey) {
        return new Link(base() + pathTemplate, null, Messages.text(titleKey), true);
    }

    /** Petit constructeur de Map ordonnee : Links.map().put("self", ...).build(). */
    public static Builder map() {
        return new Builder();
    }

    public static final class Builder {
        private final Map<String, Link> links = new LinkedHashMap<>();

        public Builder put(String rel, Link link) {
            if (link != null) {
                links.put(rel, link);
            }
            return this;
        }

        public Map<String, Link> build() {
            return links;
        }
    }
}
