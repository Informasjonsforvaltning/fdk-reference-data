package no.fdk.referencedata.digdir.provenanceactivitytype;

import no.fdk.referencedata.HarvestTestSupport;
import no.fdk.referencedata.core.ReferenceDataRegistry;
import no.fdk.referencedata.LocalHarvesterConfiguration;
import no.fdk.referencedata.container.AbstractContainerTest;
import no.fdk.referencedata.i18n.Language;
import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.ModelFactory;
import org.apache.jena.riot.Lang;
import org.apache.jena.riot.RDFDataMgr;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.client.RestClient;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
            "spring.main.allow-bean-definition-overriding=true",
            "scheduling.enabled=false",
            "application.apiKey=my-api-key",
        })
@Import(LocalHarvesterConfiguration.class)
@ActiveProfiles("test")
public class ProvenanceActivityTypeControllerIntegrationTest extends AbstractContainerTest {

    @Autowired
    private ReferenceDataRegistry registry;

    @LocalServerPort
    private int port;

    private RestClient restClient;

    @BeforeEach
    public void setup() {
        restClient = RestClient.builder()
                .baseUrl("http://localhost:" + port)
                .build();

        HarvestTestSupport.harvest(registry, "provenance-activity-type");
    }

    @Test
    public void test_if_get_all_provenance_activity_types_returns_valid_response() {
        ProvenanceActivityTypes provenanceActivityTypes =
                restClient.get().uri("/digdir/provenance-activity-types").retrieve().body(ProvenanceActivityTypes.class);
        ProvenanceActivityType first = provenanceActivityTypes.getProvenanceActivityTypes().get(0);
        assertEquals("https://data.norge.no/vocabulary/provenance-activity-type#administrative-decision", first.getUri());
        assertEquals("administrative-decision", first.getCode());
        assertEquals("administrative decision", first.getLabel().get(Language.ENGLISH.code()));
    }

    @Test
    public void test_if_get_provenance_activity_type_by_code_returns_valid_response() {
        ProvenanceActivityType provenanceActivityType =
                restClient.get().uri("/digdir/provenance-activity-types/ai-creation").retrieve().body(ProvenanceActivityType.class);

        assertNotNull(provenanceActivityType);
        assertEquals("https://data.norge.no/vocabulary/provenance-activity-type#ai-creation", provenanceActivityType.getUri());
        assertEquals("ai-creation", provenanceActivityType.getCode());
        assertEquals("AI creation", provenanceActivityType.getLabel().get(Language.ENGLISH.code()));
    }

    @Test
    public void test_provenance_activity_types_rdf_response() {
        Model rdfResponse = RDFDataMgr.loadModel("http://localhost:" + port + "/digdir/provenance-activity-types", Lang.TURTLE);
        Model expectedResponse = ModelFactory.createDefaultModel().read(String.valueOf(ProvenanceActivityTypeControllerIntegrationTest.class.getClassLoader().getResource("provenance-activity-type.ttl")));

        assertTrue(rdfResponse.isIsomorphicWith(expectedResponse));
    }
}
