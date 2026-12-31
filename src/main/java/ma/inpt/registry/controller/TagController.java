package ma.inpt.registry.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import ma.inpt.registry.dto.Views.ModelPreview;
import ma.inpt.registry.dto.Views.PageResponse;
import ma.inpt.registry.query.ModelFilter;
import ma.inpt.registry.query.PageParams;
import ma.inpt.registry.service.ModelService;
import ma.inpt.registry.web.CacheTtl;
import ma.inpt.registry.web.Formats;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/tags", produces = {Formats.JSON, Formats.XML, Formats.CSV})
@Tag(name = "tags", description = "Tags des modeles")
public class TagController {

    @Autowired
    private ModelService modelService;

    @GetMapping
    @CacheTtl(300)
    @Operation(operationId = "listTags", summary = "Liste des tags (recherche, tri, pagination)",
            description = "v1 : tableau de chaines (sujet du Devoir 1). v2 : objets {name, models, _links}. "
                    + "Tri : `name` (defaut), `-name`, `models` ou `-models` (nombre de modeles).")
    public PageResponse<Object> list(
            @Parameter(description = "Le tag contient ce texte", example = "class") @RequestParam(required = false) String q,
            @ParameterObject PageParams paging) {
        return modelService.tags(q, paging);
    }

    @GetMapping("/{name}/models")
    @CacheTtl(60)
    @Operation(operationId = "listTagModels", summary = "Modeles associes a un tag (filtres, recherche, tri, pagination)")
    public PageResponse<ModelPreview> models(@Parameter(description = "Nom du tag", example = "vision")
                                             @PathVariable("name") String tag,
                                             @ParameterObject ModelFilter filter,
                                             @ParameterObject PageParams paging) {
        return modelService.byTag(tag, filter, paging);
    }
}
