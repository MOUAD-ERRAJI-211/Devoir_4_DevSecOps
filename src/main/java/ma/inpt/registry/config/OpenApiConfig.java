package ma.inpt.registry.config;

import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.examples.Example;
import io.swagger.v3.oas.models.headers.Header;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.IntegerSchema;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.parameters.HeaderParameter;
import io.swagger.v3.oas.models.parameters.QueryParameter;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.tags.Tag;
import ma.inpt.registry.error.ErrorResponse;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springdoc.core.customizers.OperationCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Map;

/**
 * Documentation Swagger UI complete (http://localhost:8080/docs) - Devoir 3.
 * <ul>
 *   <li>trois serveurs : sans prefixe (version par l'en-tete API-Version), /v1 et /v2 ;</li>
 *   <li>en-tetes et parametres communs a toutes les operations (API-Version, Accept-Language, lang, format) ;</li>
 *   <li>reponses d'erreur communes (400, 404, 406, 500) avec le schema ErrorResponse et des exemples ;</li>
 *   <li>en-tetes de reponse documentes (ETag, Cache-Control, Link, X-Total-Count...).</li>
 * </ul>
 */
@Configuration
public class OpenApiConfig {

    private static final String DESCRIPTION = """
            API REST d'un **registre de modeles de Machine Learning** (Devoirs 1 a 3, Mouad Erraji et Abdelaziz Lahder).

            ### Versions (deux techniques)
            | Technique | Exemple |
            |---|---|
            | Chemin (URI) | `GET /v2/models` |
            | En-tete | `GET /models` avec `API-Version: 2` |

            Sans version : **v1** (contrat du Devoir 1, inchange). La **v2** ajoute les liens hypermedia (`_links`,
            HATEOAS niveau 3), une enveloppe de liste `{data, meta, _links}` et des tags avec compteur.
            Choisissez le serveur `/v2` ci-dessous pour essayer la v2.

            ### Listes : pagination, tri, filtres, recherche
            * pagination par page `?page=1&limit=5` ou par decalage `?offset=7&limit=5` ;
              en-tetes `X-Total-Count` et `Link` (first, prev, next, last) ;
            * tri multi-criteres `?sort=-downloads,name` ou `?sort=downloads:desc` ;
            * filtres (`framework`, `tag`, `minDownloads`, `metric` + `minScore`...) et recherche `?q=`.

            ### Formats (negociation de contenu)
            `Accept: application/json` (defaut), `application/xml` ou `text/csv`, avec coefficients :
            `Accept: text/csv;q=0.5, application/xml;q=0.9` -> XML. Raccourci : `?format=csv`.

            ### Langue et dates (i18n)
            `?lang=fr` ou `Accept-Language: fr` (francais) / `en` (anglais) : messages, titres des liens,
            en-tetes CSV **et format des dates** (27/12/2026 14:05:09 UTC ou 12/27/2026 02:05:09 PM UTC).
            Sans langue choisie : messages en anglais, dates ISO 8601.

            ### Cache et compression
            GET : `Cache-Control: max-age=N, must-revalidate, public`, `Expires`, `ETag` (faible), `Last-Modified`
            (ressources seules), `Vary`. `If-None-Match` / `If-Modified-Since` -> **304 Not Modified**.
            Compression gzip ou deflate selon `Accept-Encoding` et ses coefficients
            (`Accept-Encoding: gzip;q=0.5, deflate;q=1`).

            ### CORS
            Seuls les sites declares dans `app.cors.allowed-origins` (application web du bonus sur
            http://localhost:5173) peuvent appeler l'API depuis un navigateur.

            ### GraphQL (bonus)
            `POST /graphql`, abonnements par WebSocket sur `/graphql`, console GraphiQL sur `/graphiql`.
            """;

    @Bean
    public OpenAPI registryOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("ML Model Registry API")
                        .version("2.0.0")
                        .description(DESCRIPTION)
                        .contact(new Contact().name("Mouad Erraji, Abdelaziz Lahder")
                                .url("https://github.com/MOUAD-ERRAJI-211/Devoir_2_Pipeline_CI-CD"))
                        .license(new License().name("Usage pedagogique - INPT")))
                .servers(List.of(
                        new Server().url("/").description("Sans prefixe : version choisie par l'en-tete API-Version (v1 par defaut)"),
                        new Server().url("/v1").description("Version 1 (contrat du Devoir 1)"),
                        new Server().url("/v2").description("Version 2 (HATEOAS, enveloppe {data, meta, _links})")))
                .tags(List.of(
                        new Tag().name("racine").description("Point d'entree (et, en v2, liens vers les collections)"),
                        new Tag().name("users").description("Utilisateurs (data scientists)"),
                        new Tag().name("models").description("Modeles de Machine Learning"),
                        new Tag().name("evaluations").description("Resultats d'evaluation des modeles"),
                        new Tag().name("tags").description("Tags des modeles")))
                .components(new Components()
                        .addHeaders("ETag", header("Empreinte de la representation (W/\"...\") ; a renvoyer dans If-None-Match", new StringSchema()))
                        .addHeaders("Cache-Control", header("Duree de reutilisation, ex. max-age=60, must-revalidate, public", new StringSchema()))
                        .addHeaders("Expires", header("Date d'expiration de la reponse en cache", new StringSchema()))
                        .addHeaders("Vary", header("En-tetes de requete dont depend la reponse", new StringSchema()))
                        .addHeaders("Link", header("Liens de pagination RFC 8288 : first, prev, next, last", new StringSchema()))
                        .addHeaders("X-Total-Count", header("Nombre total d'elements correspondant a la requete", new IntegerSchema()))
                        .addHeaders("API-Version", header("Version de l'API qui a traite la requete (1 ou 2)", new StringSchema()))
                        .addHeaders("Content-Language", header("Langue de la reponse (fr ou en) quand le client en a choisi une", new StringSchema())));
    }

    /** Parametres communs ajoutes a chaque operation de l'API (pas a la documentation elle-meme). */
    @Bean
    public OperationCustomizer commonParameters() {
        return (operation, handlerMethod) -> {
            if (!handlerMethod.getBeanType().getPackageName().startsWith("ma.inpt.registry")) {
                return operation;
            }
            operation.addParametersItem(new HeaderParameter().name("API-Version")
                    .description("Version de l'API (technique 2). Ignore si l'URL commence par /v1 ou /v2.")
                    .schema(new StringSchema()._enum(List.of("1", "2"))._default("1")));
            operation.addParametersItem(new HeaderParameter().name("Accept-Language")
                    .description("Langue des messages et des dates, coefficients q acceptes (ex. fr, en;q=0.5)")
                    .schema(new StringSchema().example("fr")));
            operation.addParametersItem(new QueryParameter().name("lang")
                    .description("Langue (prioritaire sur Accept-Language) : fr ou en")
                    .schema(new StringSchema()._enum(List.of("fr", "en"))));
            boolean read = handlerMethod.hasMethodAnnotation(org.springframework.web.bind.annotation.GetMapping.class);
            if (read) {
                operation.addParametersItem(new QueryParameter().name("format")
                        .description("Raccourci de negociation de contenu (sinon en-tete Accept)")
                        .schema(new StringSchema()._enum(List.of("json", "xml", "csv"))));
                operation.addParametersItem(new HeaderParameter().name("If-None-Match")
                        .description("ETag d'une reponse precedente : 304 si la representation n'a pas change")
                        .schema(new StringSchema()));
                operation.addParametersItem(new HeaderParameter().name("Accept-Encoding")
                        .description("Compression acceptee avec coefficients, ex. gzip;q=0.5, deflate;q=1")
                        .schema(new StringSchema().example("gzip;q=0.5, deflate;q=1")));
            }
            return operation;
        };
    }

    /** Reponses d'erreur communes et en-tetes de reponse, ajoutes a toutes les operations. */
    @Bean
    public OpenApiCustomizer commonResponses() {
        return openApi -> {
            // schema des erreurs, reference par les reponses 400/404/406/500 ajoutees ci-dessous
            openApi.getComponents().addSchemas("ErrorResponse",
                    ModelConverters.getInstance().readAllAsResolvedSchema(ErrorResponse.class).schema);
            addCommonResponses(openApi);
        };
    }

    private static void addCommonResponses(OpenAPI openApi) {
        openApi.getPaths().forEach((path, item) -> item.readOperationsMap().forEach((method, op) -> {
            ApiResponses responses = op.getResponses();
            if (responses == null) {
                return;
            }
            responses.putIfAbsent("400", error("PARAMS_NOT_VALID ou BODY_NOT_VALID : parametre, version ou corps invalide",
                    "PARAMS_NOT_VALID", "Le format d'un parametre d'URL est invalide."));
            if (path.contains("{")) {
                responses.putIfAbsent("404", error("RESOURCE_NOT_FOUND : l'element demande n'existe pas",
                        "RESOURCE_NOT_FOUND", "L'element demande n'existe pas."));
            }
            responses.putIfAbsent("406", error("Aucun des formats demandes (Accept) n'est disponible",
                    "NOT_ACCEPTABLE", "Aucun des formats demandes n'est disponible (en-tete Accept)."));
            responses.putIfAbsent("500", error("SERVER_ERROR : erreur cote serveur", "SERVER_ERROR",
                    "Erreur cote serveur ; reessayez plus tard."));
            ApiResponse ok = responses.get("200");
            if (ok != null && method == io.swagger.v3.oas.models.PathItem.HttpMethod.GET) {
                for (String h : List.of("ETag", "Cache-Control", "Expires", "Vary", "API-Version", "Content-Language")) {
                    ok.addHeaderObject(h, new Header().$ref("#/components/headers/" + h));
                }
                if (op.getParameters() != null && op.getParameters().stream().anyMatch(p -> "page".equals(p.getName()))) {
                    ok.addHeaderObject("Link", new Header().$ref("#/components/headers/Link"));
                    ok.addHeaderObject("X-Total-Count", new Header().$ref("#/components/headers/X-Total-Count"));
                }
            }
        }));
    }

    private static Header header(String description, Schema<?> schema) {
        return new Header().description(description).schema(schema);
    }

    private static ApiResponse error(String description, String code, String message) {
        MediaType json = new MediaType().schema(new Schema<>().$ref("#/components/schemas/ErrorResponse"))
                .examples(Map.of(code, new Example().value(Map.of("error", code, "message", message))));
        return new ApiResponse().description(description).content(new Content()
                .addMediaType("application/json", json)
                .addMediaType("application/xml", new MediaType().schema(new Schema<>().$ref("#/components/schemas/ErrorResponse"))));
    }
}
