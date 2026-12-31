package ma.inpt.registry.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import ma.inpt.registry.dto.EvaluationCreate;
import ma.inpt.registry.dto.Views.EvaluationView;
import ma.inpt.registry.dto.Views.IdResponse;
import ma.inpt.registry.dto.Views.PageResponse;
import ma.inpt.registry.query.EvaluationFilter;
import ma.inpt.registry.query.PageParams;
import ma.inpt.registry.service.EvaluationService;
import ma.inpt.registry.web.CacheTtl;
import ma.inpt.registry.web.Formats;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/evaluations", produces = {Formats.JSON, Formats.XML, Formats.CSV})
@Tag(name = "evaluations", description = "Resultats d'evaluation des modeles")
public class EvaluationController {

    @Autowired
    private EvaluationService evaluationService;

    @GetMapping
    @CacheTtl(60)
    @Operation(operationId = "listEvaluations", summary = "Liste des evaluations (filtres, recherche, tri, pagination)",
            description = "Par defaut : tri par date de creation decroissante. "
                    + "Exemples : `?metric=accuracy,f1&minValue=0.9&sort=-value`, `?dataset=oxford`.")
    public PageResponse<EvaluationView> list(@ParameterObject EvaluationFilter filter,
                                             @ParameterObject PageParams paging) {
        return evaluationService.list(filter, paging);
    }

    @GetMapping("/{id}")
    @CacheTtl(300)
    @Operation(operationId = "getEvaluation", summary = "Consulter une evaluation (Devoir 3, cible du lien self de la v2)")
    public EvaluationView get(@PathVariable String id) {
        return evaluationService.get(id);
    }

    @PostMapping(consumes = Formats.JSON)
    @Operation(operationId = "createEvaluation", summary = "Creer une evaluation (author, model, metric, value obligatoires)")
    @ApiResponse(responseCode = "201", description = "Evaluation creee (en-tete Location)")
    public ResponseEntity<EvaluationView> create(@Valid @RequestBody EvaluationCreate body) {
        EvaluationView created = evaluationService.create(body);
        return Created.at("/evaluations/" + created.id(), created);
    }

    @DeleteMapping("/{id}")
    @Operation(operationId = "deleteEvaluation", summary = "Supprimer une evaluation")
    public IdResponse delete(@PathVariable String id) {
        return evaluationService.delete(id);
    }
}
