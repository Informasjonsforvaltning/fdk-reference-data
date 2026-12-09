package no.fdk.referencedata.digdir.provenanceactivitytype;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;

import no.fdk.referencedata.LocalHarvesters;
import no.fdk.referencedata.core.HarvestMetrics;
import no.fdk.referencedata.core.ReferenceDataServiceSupport;

import no.fdk.referencedata.core.ReferenceDataWriter;

import no.fdk.referencedata.container.AbstractContainerTest;
import no.fdk.referencedata.i18n.Language;
import no.fdk.referencedata.rdf.RDFSourceRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyIterable;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "scheduling.enabled=false")
@ActiveProfiles("test")
public class ProvenanceActivityTypeServiceIntegrationTest extends AbstractContainerTest {

    @Autowired
    private ProvenanceActivityTypeRepository provenanceActivityTypeRepository;

    private final RDFSourceRepository rdfSourceRepository = mock(RDFSourceRepository.class);

    @Test
    public void test_if_harvest_persists_provenance_activity_types() {
        ProvenanceActivityTypeService provenanceActivityTypeService = new ProvenanceActivityTypeService(
                LocalHarvesters.provenanceActivityType(),
                provenanceActivityTypeRepository,
                new ReferenceDataServiceSupport(new ReferenceDataWriter(rdfSourceRepository), rdfSourceRepository, new HarvestMetrics(new SimpleMeterRegistry())));

        provenanceActivityTypeService.harvestAndSave();

        final AtomicInteger counter = new AtomicInteger();
        provenanceActivityTypeRepository.findAll().forEach(provenanceActivityType -> counter.incrementAndGet());
        assertEquals(4, counter.get());

        final ProvenanceActivityType first = provenanceActivityTypeRepository.findById("https://data.norge.no/vocabulary/provenance-activity-type#collecting-from-user").orElseThrow();
        assertEquals("https://data.norge.no/vocabulary/provenance-activity-type#collecting-from-user", first.getUri());
        assertEquals("collecting-from-user", first.getCode());
        assertEquals("collecting from the user", first.getLabel().get(Language.ENGLISH.code()));
    }

    @Test
    public void test_if_harvest_rollsback_transaction_when_save_fails() {
        ProvenanceActivityTypeRepository provenanceActivityTypeRepositorySpy = spy(this.provenanceActivityTypeRepository);

        ProvenanceActivityType provenanceActivityType = ProvenanceActivityType.builder()
                .uri("http://uri.no")
                .code("PROVENANCE_ACTIVITY_TYPE")
                .label(Map.of("en", "My high-value dataset type"))
                .build();
        provenanceActivityTypeRepositorySpy.save(provenanceActivityType);

        long count = provenanceActivityTypeRepositorySpy.count();
        assertTrue(count > 0);

        when(provenanceActivityTypeRepositorySpy.saveAll(anyIterable())).thenThrow(new RuntimeException());

        new ProvenanceActivityTypeService(
                LocalHarvesters.provenanceActivityType(),
                provenanceActivityTypeRepositorySpy,
                new ReferenceDataServiceSupport(new ReferenceDataWriter(rdfSourceRepository), rdfSourceRepository, new HarvestMetrics(new SimpleMeterRegistry())));

        assertEquals(count, provenanceActivityTypeRepositorySpy.count());
    }
}
