package no.fdk.referencedata.digdir.provenanceactivitytype;

import lombok.extern.slf4j.Slf4j;
import no.fdk.referencedata.digdir.AbstractDataNorgeHarvester;
import no.fdk.referencedata.digdir.vocabulary.ProvenanceActivityTypeVocabulary;
import no.fdk.referencedata.rdf.SkosMapper;
import org.apache.jena.rdf.model.Resource;
import org.apache.jena.vocabulary.DCTerms;
import org.apache.jena.vocabulary.SKOS;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Map;

@Component
@Slf4j
public class ProvenanceActivityTypeHarvester extends AbstractDataNorgeHarvester<ProvenanceActivityType> {

    private static final String PATH = "provenance-activity-type";

    public ProvenanceActivityTypeHarvester() {
        super();
    }


    public Flux<ProvenanceActivityType> harvest() {
        log.info("Starting harvest of data.norge provenance-activity-types");
        final org.springframework.core.io.Resource rdfSource = getSource(PATH);
        if(rdfSource == null) {
            return Flux.error(new Exception("Unable to fetch provenance-activity-type distribution"));
        }

        loadModel(rdfSource);

        return Mono.justOrEmpty(getModel())
                .flatMapIterable(m -> m.listSubjectsWithProperty(SKOS.inScheme,
                        ProvenanceActivityTypeVocabulary.SCHEME).toList())
                .filter(Resource::isURIResource)
                .map(this::mapProvenanceActivityType);
    }


    private ProvenanceActivityType mapProvenanceActivityType(Resource provenanceActivityType) {
        Map<String, String> label = SkosMapper.extractLabels(provenanceActivityType);

        return ProvenanceActivityType.builder()
                .uri(provenanceActivityType.getURI())
                .code(provenanceActivityType.getProperty(DCTerms.identifier).getString().split("#")[1])
                .label(label)
                .build();
    }
}
