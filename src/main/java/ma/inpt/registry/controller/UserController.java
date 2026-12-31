package ma.inpt.registry.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import ma.inpt.registry.dto.UserCreate;
import ma.inpt.registry.dto.UserUpdate;
import ma.inpt.registry.dto.Views.EvaluationView;
import ma.inpt.registry.dto.Views.IdResponse;
import ma.inpt.registry.dto.Views.ModelPreview;
import ma.inpt.registry.dto.Views.PageResponse;
import ma.inpt.registry.dto.Views.UserFull;
import ma.inpt.registry.dto.Views.UserPreview;
import ma.inpt.registry.query.EvaluationFilter;
import ma.inpt.registry.query.ModelFilter;
import ma.inpt.registry.query.PageParams;
import ma.inpt.registry.query.UserFilter;
import ma.inpt.registry.service.EvaluationService;
import ma.inpt.registry.service.ModelService;
import ma.inpt.registry.service.Timestamped;
import ma.inpt.registry.service.UserService;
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
@RequestMapping(value = "/users", produces = {Formats.JSON, Formats.XML, Formats.CSV})
@Tag(name = "users", description = "Utilisateurs (data scientists)")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private ModelService modelService;

    @Autowired
    private EvaluationService evaluationService;

    @GetMapping
    @CacheTtl(60)
    @Operation(operationId = "listUsers", summary = "Liste des utilisateurs (filtres, recherche, tri, pagination)",
            description = "Par defaut : tri par date d'inscription decroissante. "
                    + "Exemples : `?q=salma`, `?title=dr,miss&sort=lastName`, `?country=maroc`.")
    public PageResponse<UserPreview> list(@ParameterObject UserFilter filter, @ParameterObject PageParams paging) {
        return userService.list(filter, paging);
    }

    @GetMapping("/{id}")
    @CacheTtl(120)
    @Operation(operationId = "getUser", summary = "Donnees completes d'un utilisateur",
            description = "Reponse conditionnelle (ETag / If-None-Match, Last-Modified / If-Modified-Since).")
    @ApiResponse(responseCode = "200", description = "L'utilisateur, avec les en-tetes ETag et Last-Modified")
    @ApiResponse(responseCode = "304", description = "Non modifie depuis la version en cache du client")
    public ResponseEntity<UserFull> get(@PathVariable String id, WebRequest request) {
        Timestamped<UserFull> u = userService.getWithDate(id);
        if (request.checkNotModified(u.lastModified().toEpochMilli())) {
            return null;
        }
        return ResponseEntity.ok().lastModified(u.lastModified()).body(u.body());
    }

    @PostMapping(consumes = Formats.JSON)
    @Operation(operationId = "createUser", summary = "Creer un utilisateur (firstName, lastName, email obligatoires)")
    @ApiResponse(responseCode = "201", description = "Utilisateur cree (en-tete Location)")
    public ResponseEntity<UserFull> create(@Valid @RequestBody UserCreate body) {
        UserFull created = userService.create(body);
        return Created.at("/users/" + created.id(), created);
    }

    @PatchMapping(path = "/{id}", consumes = Formats.JSON)
    @Operation(operationId = "updateUser", summary = "Modifier un utilisateur (champs envoyes seulement, email interdit)")
    public UserFull update(@PathVariable String id, @Valid @RequestBody UserUpdate body) {
        return userService.update(id, body);
    }

    @DeleteMapping("/{id}")
    @Operation(operationId = "deleteUser", summary = "Supprimer un utilisateur (ses modeles et evaluations sont supprimes)")
    public IdResponse delete(@PathVariable String id) {
        return userService.delete(id);
    }

    @GetMapping("/{id}/models")
    @CacheTtl(60)
    @Operation(operationId = "listUserModels", summary = "Modeles d'un utilisateur (filtres, recherche, tri, pagination)")
    public PageResponse<ModelPreview> models(@Parameter(description = "Id de l'utilisateur") @PathVariable String id,
                                             @ParameterObject ModelFilter filter,
                                             @ParameterObject PageParams paging) {
        return modelService.byOwner(id, filter, paging);
    }

    @GetMapping("/{id}/evaluations")
    @CacheTtl(60)
    @Operation(operationId = "listUserEvaluations", summary = "Evaluations publiees par un utilisateur (filtres, recherche, tri, pagination)")
    public PageResponse<EvaluationView> evaluations(@Parameter(description = "Id de l'utilisateur") @PathVariable String id,
                                                    @ParameterObject EvaluationFilter filter,
                                                    @ParameterObject PageParams paging) {
        return evaluationService.byAuthor(id, filter, paging);
    }
}
