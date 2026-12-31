package ma.inpt.registry.graphql;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import ma.inpt.registry.dto.EvaluationCreate;
import ma.inpt.registry.dto.ModelCreate;
import ma.inpt.registry.dto.ModelUpdate;
import ma.inpt.registry.dto.UserCreate;
import ma.inpt.registry.dto.UserUpdate;
import ma.inpt.registry.dto.Views.EvaluationView;
import ma.inpt.registry.dto.Views.ModelFull;
import ma.inpt.registry.dto.Views.PageResponse;
import ma.inpt.registry.dto.Views.UserFull;
import ma.inpt.registry.query.EvaluationFilter;
import ma.inpt.registry.query.ModelFilter;
import ma.inpt.registry.query.PageParams;
import ma.inpt.registry.query.UserFilter;
import ma.inpt.registry.service.EvaluationService;
import ma.inpt.registry.service.ModelService;
import ma.inpt.registry.service.TagCount;
import ma.inpt.registry.service.UserService;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.BatchMapping;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.graphql.data.method.annotation.SubscriptionMapping;
import org.springframework.stereotype.Controller;
import reactor.core.publisher.Flux;
import tools.jackson.databind.json.JsonMapper;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Serveur GraphQL (Devoir 3, bonus) : il reutilise les services de l'API REST (memes regles de
 * validation, memes filtres, meme base), seule la facon d'interroger change.
 */
@Controller
public class RegistryGraphQlController {

    private final UserService userService;
    private final ModelService modelService;
    private final EvaluationService evaluationService;
    private final RegistryFeed feed;
    private final JsonMapper json;
    private final Validator validator;

    public RegistryGraphQlController(UserService userService, ModelService modelService,
                                     EvaluationService evaluationService, RegistryFeed feed,
                                     JsonMapper json, Validator validator) {
        this.userService = userService;
        this.modelService = modelService;
        this.evaluationService = evaluationService;
        this.feed = feed;
        this.json = json;
        this.validator = validator;
    }

    // ================================================================ requetes

    @QueryMapping
    public PageResponse<UserFull> users(@Argument Map<String, Object> filter, @Argument String sort,
                                        @Argument Integer page, @Argument Integer limit) {
        return userService.listFull(convert(filter, UserFilter.class), new PageParams(page, null, limit, sort));
    }

    @QueryMapping
    public UserFull user(@Argument String id) {
        return userService.get(id);
    }

    @QueryMapping
    public PageResponse<ModelFull> models(@Argument Map<String, Object> filter, @Argument String sort,
                                          @Argument Integer page, @Argument Integer limit) {
        return modelService.listFull(convert(filter, ModelFilter.class), null, new PageParams(page, null, limit, sort));
    }

    @QueryMapping
    public ModelFull model(@Argument String id) {
        return modelService.get(id);
    }

    @QueryMapping
    public PageResponse<EvaluationView> evaluations(@Argument Map<String, Object> filter, @Argument String sort,
                                                    @Argument Integer page, @Argument Integer limit) {
        return evaluationService.list(convert(filter, EvaluationFilter.class), new PageParams(page, null, limit, sort));
    }

    @QueryMapping
    public EvaluationView evaluation(@Argument String id) {
        return evaluationService.get(id);
    }

    @QueryMapping
    public List<TagCount> tags(@Argument String q) {
        return modelService.tagCounts(q);
    }

    // ===================================================== champs des types (relations)

    /** Proprietaires de tous les modeles de la reponse, charges en une seule requete SQL (pas de N+1). */
    @BatchMapping(typeName = "Model", field = "owner")
    public Map<ModelFull, UserFull> owner(List<ModelFull> models) {
        Map<String, UserFull> users = userService.fullByIds(models.stream().map(m -> m.owner().id()).collect(Collectors.toSet()));
        return models.stream().distinct().collect(Collectors.toMap(Function.identity(), m -> users.get(m.owner().id())));
    }

    @BatchMapping(typeName = "Evaluation", field = "author")
    public Map<EvaluationView, UserFull> author(List<EvaluationView> evaluations) {
        Map<String, UserFull> users = userService.fullByIds(evaluations.stream().map(e -> e.author().id()).collect(Collectors.toSet()));
        return evaluations.stream().distinct().collect(Collectors.toMap(Function.identity(), e -> users.get(e.author().id())));
    }

    @BatchMapping(typeName = "Evaluation", field = "model")
    public Map<EvaluationView, ModelFull> model(List<EvaluationView> evaluations) {
        Map<String, ModelFull> models = modelService.fullByIds(evaluations.stream().map(EvaluationView::model).collect(Collectors.toSet()));
        return evaluations.stream().distinct().collect(Collectors.toMap(Function.identity(), e -> models.get(e.model())));
    }

    @SchemaMapping(typeName = "Model", field = "evaluations")
    public List<EvaluationView> modelEvaluations(ModelFull model, @Argument String metric, @Argument Integer limit) {
        EvaluationFilter f = new EvaluationFilter(null, metric, null, null, null, null, null, null, null);
        return evaluationService.byModel(model.id(), f, new PageParams(0, null, limit, null)).data();
    }

    /** Meilleure valeur : la plus haute pour accuracy / f1 / auc, la plus basse pour rmse / mae (erreurs). */
    @SchemaMapping(typeName = "Model", field = "bestScore")
    public Double bestScore(ModelFull model, @Argument String metric) {
        EvaluationFilter f = new EvaluationFilter(null, metric, null, null, null, null, null, null, null);
        List<EvaluationView> evals = evaluationService.byModel(model.id(), f, new PageParams(0, null, 50, null)).data();
        boolean lowerIsBetter = Set.of("rmse", "mae").contains(metric);
        return evals.stream().map(EvaluationView::value)
                .max(lowerIsBetter ? Comparator.reverseOrder() : Comparator.naturalOrder())
                .orElse(null);
    }

    @SchemaMapping(typeName = "User", field = "models")
    public List<ModelFull> userModels(UserFull user, @Argument Integer limit) {
        return modelService.listFull(null, user.id(), new PageParams(0, null, limit, null)).data();
    }

    @SchemaMapping(typeName = "User", field = "evaluations")
    public List<EvaluationView> userEvaluations(UserFull user, @Argument Integer limit) {
        return evaluationService.byAuthor(user.id(), null, new PageParams(0, null, limit, null)).data();
    }

    // ================================================================ mutations

    @MutationMapping
    public UserFull createUser(@Argument Map<String, Object> input) {
        return userService.create(valid(input, UserCreate.class));
    }

    @MutationMapping
    public UserFull updateUser(@Argument String id, @Argument Map<String, Object> input) {
        return userService.update(id, valid(input, UserUpdate.class));
    }

    @MutationMapping
    public String deleteUser(@Argument String id) {
        return userService.delete(id).id();
    }

    @MutationMapping
    public ModelFull createModel(@Argument Map<String, Object> input) {
        return modelService.create(valid(input, ModelCreate.class));
    }

    @MutationMapping
    public ModelFull updateModel(@Argument String id, @Argument Map<String, Object> input) {
        return modelService.update(id, valid(input, ModelUpdate.class));
    }

    @MutationMapping
    public String deleteModel(@Argument String id) {
        return modelService.delete(id).id();
    }

    @MutationMapping
    public EvaluationView createEvaluation(@Argument Map<String, Object> input) {
        return evaluationService.create(valid(input, EvaluationCreate.class));
    }

    @MutationMapping
    public String deleteEvaluation(@Argument String id) {
        return evaluationService.delete(id).id();
    }

    // ============================================================= abonnements

    @SubscriptionMapping
    public Flux<ModelFull> modelPublished(@Argument String framework) {
        return feed.models().filter(m -> framework == null || framework.equalsIgnoreCase(m.framework()));
    }

    @SubscriptionMapping
    public Flux<EvaluationView> evaluationAdded(@Argument String modelId) {
        return feed.evaluations().filter(e -> modelId == null || modelId.equals(e.model()));
    }

    // ================================================================ outils

    /** Convertit l'argument GraphQL en DTO de l'API REST (memes regles JSON) puis le valide (Bean Validation). */
    private <T> T valid(Map<String, Object> input, Class<T> type) {
        T dto = json.convertValue(input, type);
        Set<ConstraintViolation<T>> violations = validator.validate(dto);
        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }
        return dto;
    }

    private <T> T convert(Map<String, Object> filter, Class<T> type) {
        return filter == null ? null : json.convertValue(filter, type);
    }
}
