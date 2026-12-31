package ma.inpt.registry.service;

/**
 * Evenements publies apres une creation (REST ou GraphQL). Ils alimentent les abonnements
 * GraphQL (subscriptions) : un client abonne est prevenu meme si la creation vient de l'API REST.
 */
public sealed interface RegistryEvent {

    record ModelPublished(String modelId) implements RegistryEvent {
    }

    record EvaluationAdded(String evaluationId) implements RegistryEvent {
    }
}
