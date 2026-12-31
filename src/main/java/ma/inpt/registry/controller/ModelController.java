package ma.inpt.registry.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import ma.inpt.registry.dto.ModelCreate;
import ma.inpt.registry.dto.ModelUpdate;
import ma.inpt.registry.dto.Views.EvaluationView;
import ma.inpt.registry.dto.Views.IdResponse;
import ma.inpt.registry.dto.Views.ModelFull;
import ma.inpt.registry.dto.Views.ModelPreview;
import ma.inpt.registry.dto.Views.PageResponse;
import ma.inpt.registry.query.EvaluationFilter;
import ma.inpt.registry.query.ModelFilter;
import ma.inpt.registry.query.PageParams;
import ma.inpt.registry.service.EvaluationService;
import ma.inpt.registry.service.ModelService;
import ma.inpt.registry.service.Timestamped;
import ma.inpt.registry.web.CacheTtl;
import ma.inpt.registry.web.Formats;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.WebRequest;

@RestController
@RequestMapping(value = "/models", produces = {Formats.JSON, Formats.XML, Formats.CSV})
@Tag(name = "models", description = "Modeles de Machine Learning")
public class ModelController {

    @Autowired
    private ModelService modelService;

    @Autowired
    private EvaluationService evaluationService;

    @GetMapping
    @CacheTtl(60)
    @Operation(operationId = "listModels", summary = "Liste des modeles (filtres, recherche, tri, pagination)",
            description = "Par defaut : tri par date de publication decroissante, page 0, 20 elements. "
                    + "Exemples : `?q=classification&framework=pytorch,sklearn&sort=-downloads&limit=5`, "
                    + "`?metric=accuracy&minScore=0.9`, `?offset=3&limit=5`.")
    public PageResponse<ModelPreview> list(@ParameterObject ModelFilter filter, @ParameterObject PageParams paging) {
        return modelService.list(filter, paging);
    }

    @GetMapping("/{id}")
    @CacheTtl(120)
    @Operation(operationId = "getModel", summary = "Donnees completes d'un modele",
            description = "Reponse conditionnelle : avec `If-None-Match` (ETag) ou `If-Modified-Since` "
                    + "(Last-Modified), le serveur repond 304 Not Modified si le modele n'a pas change.")
    @ApiResponse(responseCode = "200", description = "Le modele, avec les en-tetes ETag et Last-Modified")
    @ApiResponse(responseCode = "304", description = "Non modifie depuis la version en cache du client")
    public ResponseEntity<ModelFull> get(@PathVariable String id, WebRequest request) {
        Timestamped<ModelFull> m = modelService.getWithDate(id);
        if (request.checkNotModified(m.lastModified().toEpochMilli())) {
            return null;
        }
        return ResponseEntity.ok().lastModified(m.lastModified()).body(m.body());
    }

    @PostMapping(consumes = Formats.JSON)
    @Operation(operationId = "createModel", summary = "Creer un modele (owner, name, framework, version obligatoires)",
            description = "Renvoie 201 Created, le modele cree et son adresse dans l'en-tete Location.")
    @ApiResponse(responseCode = "201", description = "Modele cree")
    public ResponseEntity<ModelFull> create(@Valid @RequestBody ModelCreate body) {
        ModelFull created = modelService.create(body);
        return Created.at("/models/" + created.id(), created);
    }

    @PatchMapping(path = "/{id}", consumes = Formats.JSON)
    @Operation(operationId = "updateModel", summary = "Modifier un modele (owner interdit)")
    public ModelFull update(@PathVariable String id, @Valid @RequestBody ModelUpdate body) {
        return modelService.update(id, body);
    }

    @DeleteMapping("/{id}")
    @Operation(operationId = "deleteModel", summary = "Supprimer un modele (ses evaluations sont supprimees)")
    public IdResponse delete(@PathVariable String id) {
        return modelService.delete(id);
    }

    @GetMapping("/{id}/evaluations")
    @CacheTtl(60)
    @Operation(operationId = "listModelEvaluations", summary = "Evaluations d'un modele (filtres, recherche, tri, pagination)",
            description = "Exemple : `?metric=accuracy&sort=-value`.")
    public PageResponse<EvaluationView> evaluations(@Parameter(description = "Id du modele") @PathVariable String id,
                                                    @ParameterObject EvaluationFilter filter,
                                                    @ParameterObject PageParams paging) {
        return evaluationService.byModel(id, filter, paging);
    }
}
