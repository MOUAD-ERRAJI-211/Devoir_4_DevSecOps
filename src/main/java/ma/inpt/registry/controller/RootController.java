package ma.inpt.registry.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import ma.inpt.registry.web.ApiVersion;
import ma.inpt.registry.web.CacheTtl;
import ma.inpt.registry.web.Formats;
import ma.inpt.registry.web.Links;
import ma.inpt.registry.web.Messages;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Point d'entree : verifie que l'API repond et quelle version est deployee (pipeline du Devoir 2).
 * En v2, c'est aussi le point de depart de la navigation hypermedia (HATEOAS).
 */
@RestController
@Tag(name = "racine", description = "Point d'entree de l'API")
public class RootController {

    /** Commit d'origine de l'image (variable APP_VERSION fixee au build Docker), "dev" en local. */
    @Value("${app.version:dev}")
    private String version;

    @GetMapping(value = "/", produces = {Formats.JSON, Formats.XML})
    @CacheTtl(30)
    @Operation(operationId = "getRoot", summary = "Point d'entree : message, commit deploye, version d'API et (v2) liens vers les collections")
    public Map<String, Object> root() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("message", Messages.text("root.message"));
        body.put("version", version);
        body.put("docs", "/docs");
        body.put("apiVersion", ApiVersion.current());
        if (ApiVersion.isV2()) {
            body.put("_links", Links.map()
                    .put("self", Links.get("/"))
                    .put("users", Links.get("/users"))
                    .put("models", Links.get("/models"))
                    .put("searchModels", Links.template("/models{?q,framework,tag,metric,minScore,sort,page,limit}",
                            "link.models.search"))
                    .put("evaluations", Links.get("/evaluations"))
                    .put("tags", Links.get("/tags"))
                    .put("createUser", Links.action("/users", "POST", "link.user.create"))
                    .put("createModel", Links.action("/models", "POST", "link.model.create"))
                    .build());
        }
        return body;
    }
}
