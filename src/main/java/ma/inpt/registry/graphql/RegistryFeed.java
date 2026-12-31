package ma.inpt.registry.graphql;

import ma.inpt.registry.dto.Views.EvaluationView;
import ma.inpt.registry.dto.Views.ModelFull;
import ma.inpt.registry.service.EvaluationService;
import ma.inpt.registry.service.ModelService;
import ma.inpt.registry.service.RegistryEvent;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

import java.util.function.Supplier;

/**
 * Flux d'evenements des abonnements GraphQL (subscriptions).
 * Une creation, par GraphQL comme par l'API REST, publie un RegistryEvent ; une fois la transaction
 * validee, la ressource creee est envoyee a tous les clients abonnes.
 */
@Component
public class RegistryFeed {

    private final Sinks.Many<ModelFull> models = Sinks.many().multicast().directBestEffort();
    private final Sinks.Many<EvaluationView> evaluations = Sinks.many().multicast().directBestEffort();

    private final ModelService modelService;
    private final EvaluationService evaluationService;
    private final TransactionTemplate newTransaction;

    public RegistryFeed(ModelService modelService, EvaluationService evaluationService,
                        PlatformTransactionManager transactionManager) {
        this.modelService = modelService;
        this.evaluationService = evaluationService;
        this.newTransaction = new TransactionTemplate(transactionManager);
        this.newTransaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        this.newTransaction.setReadOnly(true);
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onModel(RegistryEvent.ModelPublished event) {
        models.tryEmitNext(outsideRequest(() -> modelService.get(event.modelId())));
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onEvaluation(RegistryEvent.EvaluationAdded event) {
        evaluations.tryEmitNext(outsideRequest(() -> evaluationService.get(event.evaluationId())));
    }

    public Flux<ModelFull> models() {
        return models.asFlux();
    }

    public Flux<EvaluationView> evaluations() {
        return evaluations.asFlux();
    }

    /**
     * La representation envoyee aux abonnes ne depend pas de la requete REST qui a cree la ressource
     * (ni de sa langue, ni de sa version) : dates ISO, pas de liens.
     */
    private <T> T outsideRequest(Supplier<T> work) {
        RequestAttributes saved = RequestContextHolder.getRequestAttributes();
        RequestContextHolder.resetRequestAttributes();
        try {
            return newTransaction.execute(status -> work.get());
        } finally {
            RequestContextHolder.setRequestAttributes(saved);
        }
    }
}
