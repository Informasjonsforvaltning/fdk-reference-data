package no.fdk.referencedata.digdir.provenanceactivitytype;

import no.fdk.referencedata.LocalHarvesters;
import no.fdk.referencedata.i18n.Language;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@ActiveProfiles("test")
public class ProvenanceActivityTypeHarvesterTest {

    @Test
    public void test_fetch_provenance_activity_types() {
        ProvenanceActivityTypeHarvester harvester = LocalHarvesters.provenanceActivityType();

        assertNotNull(harvester.getSource("provenance-activity-type"));
        assertEquals("provenance-activity-type.ttl", harvester.getSource("provenance-activity-type").getFilename());

        List<ProvenanceActivityType> provenanceActivityTypes = harvester.harvest().collectList().block();
        assertNotNull(provenanceActivityTypes);
        assertEquals(4, provenanceActivityTypes.size());

        ProvenanceActivityType thirdParty = provenanceActivityTypes.stream()
                .filter(t -> "collecting-from-third-party".equals(t.getCode()))
                .findFirst()
                .orElseThrow();
        assertEquals("https://data.norge.no/vocabulary/provenance-activity-type#collecting-from-third-party", thirdParty.getUri());
        assertEquals("collecting from third party", thirdParty.getLabel().get(Language.ENGLISH.code()));
        assertEquals("innhenting fra tredjepart", thirdParty.getLabel().get(Language.NORWEGIAN_BOKMAAL.code()));
    }

}
