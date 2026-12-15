package no.fdk.referencedata.adms.status;

import no.fdk.referencedata.rdf.RDFUtils;
import org.apache.jena.riot.Lang;

import no.fdk.referencedata.rdf.SkosMapper;

import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.ModelFactory;
import org.apache.jena.rdf.model.Resource;
import org.apache.jena.vocabulary.RDF;
import org.apache.jena.vocabulary.SKOS;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


@Service
public class ADMSStatusImporter {


    private Model model;

    List<ADMSStatus> importFromSource() {
        model = ModelFactory.createDefaultModel();
        RDFUtils.readClasspathResource(model, "rdf/adms-status.ttl", Lang.TURTLE);

        List<Resource> concepts = model.listResourcesWithProperty(RDF.type, SKOS.Concept).toList();

        return concepts.stream()
                .map(ADMSStatusImporter::extractADMSStatusFromModel)
                .sorted(Comparator.comparing(ADMSStatus::getUri))
                .collect(Collectors.toList());
    }

    Model getModel() {
        return model;
    }

    private static ADMSStatus extractADMSStatusFromModel(Resource specResource) {
        Map<String, String> label = SkosMapper.extractLabels(specResource);

        return ADMSStatus.builder()
                .uri(specResource.getURI())
                .code(specResource.getProperty(SKOS.notation).getObject().toString())
                .label(label)
                .build();
    }
}
