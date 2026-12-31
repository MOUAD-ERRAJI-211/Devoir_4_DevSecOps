package ma.inpt.registry;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** Devoir 3 (bonus) : le serveur GraphQL offre les memes fonctionnalites que l'API REST. */
@SpringBootTest(properties = "app.seed.enabled=false")
@AutoConfigureMockMvc
class GraphQlApiTest extends ApiTestSupport {

    /** POST /graphql ; le serveur GraphQL repond de facon asynchrone, MockMvc attend la fin. */
    private Res graphql(String query) throws Exception {
        MvcResult started = mvc.perform(MockMvcRequestBuilders.post("/graphql")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"query\": " + quote(query) + "}")).andReturn();
        MvcResult done = started.getRequest().isAsyncStarted()
                ? mvc.perform(MockMvcRequestBuilders.asyncDispatch(started)).andReturn() : started;
        return new Res(done.getResponse().getStatus(),
                done.getResponse().getContentAsString(StandardCharsets.UTF_8));
    }

    private static String quote(String s) {
        return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
    }

    @Test
    void oneQueryReturnsAModelWithItsOwnerAndEvaluations() throws Exception {
        String owner = createUser("owner@example.com");
        String model = createModel(owner, "alpha-vision", "[\"vision\"]");
        createEvaluation(owner, model, "accuracy", 0.95);

        Res r = graphql("{ model(id: \"" + model + "\") { name owner { email } evaluations { metric value } "
                + "bestScore(metric: \"accuracy\") } }");
        assertThat(r.status()).isEqualTo(200);
        assertThat((String) r.json("$.data.model.name")).isEqualTo("alpha-vision");
        assertThat((String) r.json("$.data.model.owner.email")).isEqualTo("owner@example.com");
        assertThat((Double) r.json("$.data.model.bestScore")).isEqualTo(0.95);
        assertThat((List<String>) r.json("$.data.model.evaluations[*].metric")).containsExactly("accuracy");
    }

    @Test
    void mutationsUseTheSameValidationAsRest() throws Exception {
        String owner = createUser("owner@example.com");
        Res created = graphql("mutation { createModel(input: {name: \"gql-model\", framework: \"sklearn\", "
                + "version: \"1.0.0\", owner: \"" + owner + "\", tags: [\"Demo\"]}) { id tags } }");
        assertThat((List<String>) created.json("$.data.createModel.tags")).containsExactly("demo");

        Res invalid = graphql("mutation { createModel(input: {name: \"x\", framework: \"keras\", "
                + "version: \"1\", owner: \"" + owner + "\"}) { id } }");
        assertThat((String) invalid.json("$.errors[0].extensions.code")).isEqualTo("BODY_NOT_VALID");

        Res missing = graphql("{ model(id: \"aaaaaaaaaaaaaaaaaaaaaaaa\") { name } }");
        assertThat((String) missing.json("$.errors[0].extensions.code")).isEqualTo("RESOURCE_NOT_FOUND");
    }
}
