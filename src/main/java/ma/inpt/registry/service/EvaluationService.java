package ma.inpt.registry.service;

import ma.inpt.registry.dao.EvaluationRepository;
import ma.inpt.registry.dao.MlModelRepository;
import ma.inpt.registry.dao.UserRepository;
import ma.inpt.registry.dto.EvaluationCreate;
import ma.inpt.registry.dto.Views.EvaluationView;
import ma.inpt.registry.dto.Views.IdResponse;
import ma.inpt.registry.dto.Views.PageResponse;
import ma.inpt.registry.error.ApiException;
import ma.inpt.registry.error.ErrorCode;
import ma.inpt.registry.model.Evaluation;
import ma.inpt.registry.model.MlModel;
import ma.inpt.registry.model.User;
import ma.inpt.registry.query.EvaluationFilter;
import ma.inpt.registry.query.PageParams;
import ma.inpt.registry.query.SortSpec;
import ma.inpt.registry.query.Specs;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EvaluationService {

    @Autowired
    private EvaluationRepository evaluationRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private ModelService modelService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MlModelRepository modelRepository;

    @Autowired
    private ApplicationEventPublisher events;

    @Transactional(readOnly = true)
    public PageResponse<EvaluationView> list(EvaluationFilter filter, PageParams paging) {
        return Paging.toResponse(evaluationRepository.findAll(
                Specs.evaluations(filter, null, null), Paging.of(paging, SortSpec.EVALUATIONS)), Mapper::evaluation);
    }

    @Transactional(readOnly = true)
    public PageResponse<EvaluationView> byModel(String modelId, EvaluationFilter filter, PageParams paging) {
        modelService.find(modelId);
        return Paging.toResponse(evaluationRepository.findAll(
                Specs.evaluations(filter, modelId, null), Paging.of(paging, SortSpec.EVALUATIONS)), Mapper::evaluation);
    }

    @Transactional(readOnly = true)
    public PageResponse<EvaluationView> byAuthor(String userId, EvaluationFilter filter, PageParams paging) {
        userService.find(userId);
        return Paging.toResponse(evaluationRepository.findAll(
                Specs.evaluations(filter, null, userId), Paging.of(paging, SortSpec.EVALUATIONS)), Mapper::evaluation);
    }

    /** Devoir 3 : consultation d'une evaluation (cible du lien "self" de la v2). */
    @Transactional(readOnly = true)
    public EvaluationView get(String id) {
        Paging.checkId(id);
        return Mapper.evaluation(evaluationRepository.findById(id)
                .orElseThrow(() -> new ApiException(ErrorCode.RESOURCE_NOT_FOUND)));
    }

    @Transactional
    public EvaluationView create(EvaluationCreate body) {
        User author = userRepository.findById(body.author())
                .orElseThrow(() -> new ApiException(ErrorCode.BODY_NOT_VALID, "detail.author.unknown"));
        MlModel model = modelRepository.findById(body.model())
                .orElseThrow(() -> new ApiException(ErrorCode.BODY_NOT_VALID, "detail.model.unknown"));
        Evaluation e = new Evaluation();
        e.setMetric(body.metric());
        e.setValue(body.value());
        e.setDatasetName(body.datasetName());
        e.setComment(body.comment());
        e.setAuthor(author);
        e.setModel(model);
        Evaluation saved = evaluationRepository.save(e);
        events.publishEvent(new RegistryEvent.EvaluationAdded(saved.getId()));
        return Mapper.evaluation(saved);
    }

    @Transactional
    public IdResponse delete(String id) {
        Paging.checkId(id);
        Evaluation e = evaluationRepository.findById(id)
                .orElseThrow(() -> new ApiException(ErrorCode.RESOURCE_NOT_FOUND));
        evaluationRepository.delete(e);
        return new IdResponse(id);
    }
}
