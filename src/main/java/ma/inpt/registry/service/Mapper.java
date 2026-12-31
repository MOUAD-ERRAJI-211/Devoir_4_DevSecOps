package ma.inpt.registry.service;

import ma.inpt.registry.dto.Link;
import ma.inpt.registry.dto.LocationDto;
import ma.inpt.registry.dto.Views.EvaluationView;
import ma.inpt.registry.dto.Views.ModelFull;
import ma.inpt.registry.dto.Views.ModelPreview;
import ma.inpt.registry.dto.Views.TagView;
import ma.inpt.registry.dto.Views.UserFull;
import ma.inpt.registry.dto.Views.UserPreview;
import ma.inpt.registry.model.Evaluation;
import ma.inpt.registry.model.Location;
import ma.inpt.registry.model.MlModel;
import ma.inpt.registry.model.User;
import ma.inpt.registry.web.ApiVersion;
import ma.inpt.registry.web.DateFormats;
import ma.inpt.registry.web.Links;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * Transforme les entites en representations du sujet (User Preview, Model Full...).
 * Devoir 3 : les dates suivent la langue choisie (DateFormats) et, en v2, chaque representation
 * recoit ses liens hypermedia (_links).
 */
public final class Mapper {

    private Mapper() {
    }

    static String iso(Instant instant) {
        return DateFormats.dateTime(instant);
    }

    public static UserPreview userPreview(User u) {
        Map<String, Link> links = ApiVersion.isV2()
                ? Links.map().put("self", Links.get("/users/" + u.getId())).build() : null;
        return new UserPreview(u.getId(), u.getTitle(), u.getFirstName(), u.getLastName(), u.getPicture(), links);
    }

    public static UserFull userFull(User u) {
        Location l = u.getLocation();
        LocationDto location = (l == null || l.isEmpty()) ? null
                : new LocationDto(l.getStreet(), l.getCity(), l.getState(), l.getCountry(), l.getTimezone());
        Map<String, Link> links = null;
        if (ApiVersion.isV2()) {
            String self = "/users/" + u.getId();
            links = Links.map()
                    .put("self", Links.get(self))
                    .put("models", Links.get(self + "/models"))
                    .put("evaluations", Links.get(self + "/evaluations"))
                    .put("update", Links.action(self, "PATCH", "link.user.update"))
                    .put("delete", Links.action(self, "DELETE", "link.user.delete"))
                    .put("collection", Links.get("/users"))
                    .build();
        }
        return new UserFull(u.getId(), u.getTitle(), u.getFirstName(), u.getLastName(), u.getPicture(),
                u.getEmail(), u.getOrganization(), DateFormats.date(u.getDateOfBirth()),
                iso(u.getRegisterDate()), u.getPhone(), location, links);
    }

    /** Apercu : la description est limitee a 50 caracteres. */
    public static ModelPreview modelPreview(MlModel m) {
        String desc = m.getDescription();
        if (desc != null && desc.length() > 50) {
            desc = desc.substring(0, 47) + "...";
        }
        Map<String, Link> links = ApiVersion.isV2()
                ? Links.map()
                    .put("self", Links.get("/models/" + m.getId()))
                    .put("owner", Links.get("/users/" + m.getOwner().getId()))
                    .put("evaluations", Links.get("/models/" + m.getId() + "/evaluations"))
                    .build()
                : null;
        return new ModelPreview(m.getId(), m.getName(), desc, m.getFramework(), m.getVersion(),
                m.getDownloads(), List.copyOf(m.getTags()), iso(m.getPublishDate()), userPreview(m.getOwner()), links);
    }

    public static ModelFull modelFull(MlModel m) {
        Map<String, Link> links = null;
        if (ApiVersion.isV2()) {
            String self = "/models/" + m.getId();
            Links.Builder b = Links.map()
                    .put("self", Links.get(self))
                    .put("owner", Links.get("/users/" + m.getOwner().getId()))
                    .put("evaluations", Links.get(self + "/evaluations"))
                    .put("addEvaluation", Links.action("/evaluations", "POST", "link.evaluation.create"))
                    .put("update", Links.action(self, "PATCH", "link.model.update"))
                    .put("delete", Links.action(self, "DELETE", "link.model.delete"))
                    .put("collection", Links.get("/models"));
            for (String tag : m.getTags()) {
                b.put("tag:" + tag, Links.get("/tags/" + encode(tag) + "/models"));
            }
            links = b.build();
        }
        return new ModelFull(m.getId(), m.getName(), m.getDescription(), m.getFramework(), m.getVersion(),
                m.getArtifactUrl(), m.getDownloads(), List.copyOf(m.getTags()), iso(m.getPublishDate()),
                userPreview(m.getOwner()), links);
    }

    /** L'auteur est un User Preview, le modele est seulement son id (lien "model" en v2). */
    public static EvaluationView evaluation(Evaluation e) {
        Map<String, Link> links = null;
        if (ApiVersion.isV2()) {
            String self = "/evaluations/" + e.getId();
            links = Links.map()
                    .put("self", Links.get(self))
                    .put("model", Links.get("/models/" + e.getModel().getId()))
                    .put("author", Links.get("/users/" + e.getAuthor().getId()))
                    .put("delete", Links.action(self, "DELETE", "link.evaluation.delete"))
                    .build();
        }
        return new EvaluationView(e.getId(), e.getMetric(), e.getValue(), e.getDatasetName(), e.getComment(),
                userPreview(e.getAuthor()), e.getModel().getId(), iso(e.getPublishDate()), links);
    }

    /** Tag : une simple chaine en v1 (sujet du Devoir 1), un objet avec compteur et lien en v2. */
    public static Object tag(TagCount t) {
        if (!ApiVersion.isV2()) {
            return t.name();
        }
        return new TagView(t.name(), t.models(),
                Links.map().put("models", Links.get("/tags/" + encode(t.name()) + "/models")).build());
    }

    private static String encode(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8).replace("+", "%20");
    }
}
