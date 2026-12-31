package ma.inpt.registry;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.zip.GZIPInputStream;
import java.util.zip.InflaterInputStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;

/** Devoir 3 : chaque fonctionnalite demandee est verifiee a chaque build du pipeline. */
@SpringBootTest(properties = "app.seed.enabled=false")
@AutoConfigureMockMvc
class Devoir3FeaturesTest extends ApiTestSupport {

    private String owner;
    private String modelA;

    @BeforeEach
    void data() throws Exception {
        owner = createUser("owner@example.com");
        String other = createUser("other@example.com");
        modelA = createModel(owner, "alpha-vision", "[\"vision\", \"classification\"]");
        createModel(owner, "beta-nlp", "[\"nlp\"]");
        createModel(other, "gamma-tabular", "[\"tabular\", \"classification\"]");
        createModel(other, "delta-vision", "[\"vision\"]");
        String nlp = createModel(other, "epsilon-speech", "[\"speech\"]");
        createModel(other, "zeta-forecast", "[\"timeseries\"]");
        assertThat(createEvaluation(owner, modelA, "accuracy", 0.95).status()).isEqualTo(201);
        assertThat(createEvaluation(owner, nlp, "accuracy", 0.70).status()).isEqualTo(201);
        patch("/models/" + modelA, "{\"downloads\": 500, \"framework\": \"pytorch\"}");
    }

    /** Requete GET construite par MockMvc (avec en-tetes), a executer avec call(). */
    private static MockHttpServletRequestBuilder req(String url) {
        return org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get(url);
    }

    private MockHttpServletResponse call(MockHttpServletRequestBuilder request) throws Exception {
        return mvc.perform(request).andReturn().getResponse();
    }

    // ----------------------------------------------- pagination, tri, filtres, recherche

    @Test
    void searchFilterSortAndBothPaginationModes() throws Exception {
        Res search = get("/models?q=vision");
        assertThat((Integer) search.json("$.total")).isEqualTo(2);

        Res filtered = get("/models?framework=pytorch&tag=vision,nlp");
        assertThat((List<String>) filtered.json("$.data[*].name")).containsExactly("alpha-vision");

        Res byMetric = get("/models?metric=accuracy&minScore=0.9");
        assertThat((List<String>) byMetric.json("$.data[*].name")).containsExactly("alpha-vision");

        Res sorted = get("/models?sort=name&limit=5&page=1");
        assertThat((List<String>) sorted.json("$.data[*].name")).containsExactly("zeta-forecast");
        assertThat((Integer) sorted.json("$.total")).isEqualTo(6);

        Res offset = get("/models?sort=name&offset=2&limit=5");
        assertThat((List<String>) offset.json("$.data[*].name"))
                .containsExactly("delta-vision", "epsilon-speech", "gamma-tabular", "zeta-forecast");

        MockHttpServletResponse headers = call(req("/models?limit=5&sort=-downloads"));
        assertThat(headers.getHeader("X-Total-Count")).isEqualTo("6");
        assertThat(headers.getHeader("Link")).contains("rel=\"next\"").contains("page=1");

        assertThat(get("/models?sort=price").status()).isEqualTo(400);
        assertThat(get("/models?framework=keras").status()).isEqualTo(400);
        assertThat(get("/models?minDownloads=abc").json("$.error").toString()).isEqualTo("PARAMS_NOT_VALID");
        assertThat(get("/models?page=1&offset=3").status()).isEqualTo(400);
    }

    // ----------------------------------------------------------------- versions

    @Test
    void versionInPathOrHeader() throws Exception {
        Res v1 = get("/models/" + modelA);
        assertThat(v1.body()).doesNotContain("_links");

        Res v2path = get("/v2/models/" + modelA);
        assertThat((String) v2path.json("$._links.self.href")).endsWith("/v2/models/" + modelA);
        assertThat((String) v2path.json("$._links.update.method")).isEqualTo("PATCH");

        MockHttpServletResponse v2header = call(req("/models?limit=5").header("API-Version", "2"));
        assertThat(v2header.getHeader("API-Version")).isEqualTo("2");
        assertThat(v2header.getContentAsString()).contains("\"meta\"").contains("\"next\"");

        assertThat(call(req("/models").header("API-Version", "9")).getStatus()).isEqualTo(400);
        assertThat(get("/v3/models").status()).isEqualTo(404);
    }

    // ------------------------------------------------------ negociation de contenu

    @Test
    void contentNegotiationWithQualityFactors() throws Exception {
        MockHttpServletResponse xml = call(req("/models/" + modelA).header("Accept", "application/xml"));
        assertThat(xml.getContentType()).startsWith("application/xml");
        assertThat(xml.getContentAsString()).startsWith("<model>").contains("<name>alpha-vision</name>");

        MockHttpServletResponse preferXml = call(req("/models")
                .header("Accept", "text/csv;q=0.5, application/xml;q=0.9"));
        assertThat(preferXml.getContentType()).startsWith("application/xml");

        MockHttpServletResponse csv = call(req("/models?sort=name").header("Accept", "text/csv"));
        assertThat(csv.getContentType()).startsWith("text/csv");
        String[] lines = csv.getContentAsString(StandardCharsets.UTF_8).split("\r\n");
        assertThat(lines[0]).startsWith("id,name,description");
        assertThat(lines).hasSize(7);

        assertThat(call(req("/models?format=csv")).getContentType()).startsWith("text/csv");
        assertThat(call(req("/models").header("Accept", "application/pdf")).getStatus()).isEqualTo(406);
    }

    // ------------------------------------------------------------------- CORS

    @Test
    void corsAllowsOnlyDeclaredOrigins() throws Exception {
        MockHttpServletResponse allowed = call(options("/models")
                .header("Origin", "http://localhost:5173")
                .header("Access-Control-Request-Method", "PATCH"));
        assertThat(allowed.getStatus()).isEqualTo(200);
        assertThat(allowed.getHeader("Access-Control-Allow-Origin")).isEqualTo("http://localhost:5173");

        MockHttpServletResponse denied = call(options("/models")
                .header("Origin", "http://evil.example.com")
                .header("Access-Control-Request-Method", "GET"));
        assertThat(denied.getStatus()).isEqualTo(403);
    }

    // ------------------------------------------------------------------- cache

    @Test
    void cachingHeadersAndConditionalRequests() throws Exception {
        MockHttpServletResponse first = call(req("/models/" + modelA));
        assertThat(first.getHeader("Cache-Control")).contains("max-age=120").contains("must-revalidate");
        assertThat(first.getHeader("Expires")).isNotNull();
        assertThat(first.getHeader("Last-Modified")).isNotNull();
        assertThat(first.getHeaderValues("Vary").toString()).contains("Accept-Language");
        String etag = first.getHeader("ETag");
        assertThat(etag).startsWith("W/\"");

        assertThat(call(req("/models/" + modelA).header("If-None-Match", etag)).getStatus()).isEqualTo(304);
        assertThat(call(req("/models/" + modelA).header("If-Modified-Since", first.getHeader("Last-Modified")))
                .getStatus()).isEqualTo(304);

        patch("/models/" + modelA, "{\"downloads\": 501}");
        assertThat(call(req("/models/" + modelA).header("If-None-Match", etag)).getStatus()).isEqualTo(200);
    }

    // ------------------------------------------------------------- compression

    @Test
    void compressionFollowsAcceptEncodingPreferences() throws Exception {
        MockHttpServletResponse plain = call(req("/models"));
        assertThat(plain.getHeader("Content-Encoding")).isNull();

        MockHttpServletResponse gzip = call(req("/models").header("Accept-Encoding", "gzip, deflate"));
        assertThat(gzip.getHeader("Content-Encoding")).isEqualTo("gzip");
        String unzipped = new String(new GZIPInputStream(new ByteArrayInputStream(gzip.getContentAsByteArray()))
                .readAllBytes(), StandardCharsets.UTF_8);
        assertThat(unzipped).isEqualTo(plain.getContentAsString(StandardCharsets.UTF_8));
        assertThat(gzip.getContentAsByteArray().length).isLessThan(plain.getContentAsByteArray().length);

        MockHttpServletResponse deflate = call(req("/models").header("Accept-Encoding", "gzip;q=0.4, deflate;q=0.9"));
        assertThat(deflate.getHeader("Content-Encoding")).isEqualTo("deflate");
        String inflated = new String(new InflaterInputStream(new ByteArrayInputStream(deflate.getContentAsByteArray()))
                .readAllBytes(), StandardCharsets.UTF_8);
        assertThat(inflated).isEqualTo(unzipped);

        assertThat(call(req("/models").header("Accept-Encoding", "gzip;q=0, deflate;q=0"))
                .getHeader("Content-Encoding")).isNull();
    }

    // ---------------------------------------------------------- i18n et dates

    @Test
    void languageAndDateFormatSwitch() throws Exception {
        Res iso = get("/users/" + owner);
        assertThat((String) iso.json("$.registerDate")).matches("\\d{4}-\\d{2}-\\d{2}T.*Z");

        MockHttpServletResponse fr = call(req("/users/" + owner).header("Accept-Language", "fr"));
        assertThat(fr.getHeader("Content-Language")).isEqualTo("fr");
        assertThat(fr.getContentAsString(StandardCharsets.UTF_8)).containsPattern("\\d{2}/\\d{2}/\\d{4} \\d{2}:\\d{2}:\\d{2} UTC");

        Res en = get("/users/" + owner + "?lang=en");
        assertThat((String) en.json("$.registerDate")).matches("\\d{2}/\\d{2}/\\d{4} \\d{2}:\\d{2}:\\d{2} (AM|PM) UTC");

        Res frError = get("/models?sort=price&lang=fr");
        assertThat((String) frError.json("$.detail")).startsWith("Champ de tri inconnu");

        MockHttpServletResponse qValues = call(req("/models/123").header("Accept-Language", "de;q=1, fr;q=0.8, en;q=0.5"));
        assertThat(qValues.getContentAsString(StandardCharsets.UTF_8)).contains("invalide");
    }

    // ------------------------------------------------------------- HATEOAS

    @Test
    void hateoasLinksLetTheClientNavigate() throws Exception {
        Res root = get("/v2/");
        assertThat((String) root.json("$._links.models.href")).endsWith("/v2/models");
        assertThat((Boolean) root.json("$._links.searchModels.templated")).isTrue();

        Res page = get("/v2/models?limit=5&sort=name");
        String next = page.json("$._links.next.href");
        assertThat(next).contains("page=1").contains("sort=name");
        Res second = get(next.substring(next.indexOf("/v2/")));
        assertThat((List<String>) second.json("$.data[*].name")).containsExactly("zeta-forecast");

        String ownerLink = get("/v2/models/" + modelA).json("$._links.owner.href");
        assertThat((String) get(ownerLink.substring(ownerLink.indexOf("/v2/"))).json("$.id")).isEqualTo(owner);
    }
}
