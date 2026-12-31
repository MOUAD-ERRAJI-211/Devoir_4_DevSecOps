package ma.inpt.registry.graphql;

import graphql.GraphQLError;
import graphql.GraphqlErrorBuilder;
import graphql.schema.DataFetchingEnvironment;
import jakarta.validation.ConstraintViolationException;
import ma.inpt.registry.error.ApiException;
import ma.inpt.registry.error.ErrorCode;
import ma.inpt.registry.web.Messages;
import org.springframework.graphql.execution.DataFetcherExceptionResolverAdapter;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;

import java.util.Map;
import java.util.stream.Collectors;

/**
 * Erreurs GraphQL : les memes codes que l'API REST (RESOURCE_NOT_FOUND, BODY_NOT_VALID...),
 * places dans "extensions.code" de chaque erreur, avec un message traduit.
 */
@Component
public class GraphQlErrors extends DataFetcherExceptionResolverAdapter {

    @Override
    protected GraphQLError resolveToSingleError(Throwable ex, DataFetchingEnvironment env) {
        if (ex instanceof ApiException api) {
            String message = Messages.text("error." + api.getCode().name());
            if (api.getMessageKey() != null) {
                message += " " + Messages.text(api.getMessageKey(), api.getArgs());
            }
            return error(env, api.getCode() == ErrorCode.RESOURCE_NOT_FOUND ? ErrorType.NOT_FOUND : ErrorType.BAD_REQUEST,
                    api.getCode().name(), message);
        }
        if (ex instanceof ConstraintViolationException cv) {
            String details = cv.getConstraintViolations().stream()
                    .map(v -> v.getPropertyPath() + " : " + v.getMessage())
                    .sorted()
                    .collect(Collectors.joining(" ; "));
            return error(env, ErrorType.BAD_REQUEST, ErrorCode.BODY_NOT_VALID.name(),
                    Messages.text("error.BODY_NOT_VALID") + " " + details);
        }
        if (ex instanceof JacksonException || ex instanceof IllegalArgumentException) {
            return error(env, ErrorType.BAD_REQUEST, ErrorCode.BODY_NOT_VALID.name(),
                    Messages.text("error.BODY_NOT_VALID") + " " + Messages.text("detail.body.unreadable"));
        }
        return null;
    }

    private static GraphQLError error(DataFetchingEnvironment env, ErrorType type, String code, String message) {
        return GraphqlErrorBuilder.newError(env).errorType(type).message(message)
                .extensions(Map.of("code", code)).build();
    }
}
