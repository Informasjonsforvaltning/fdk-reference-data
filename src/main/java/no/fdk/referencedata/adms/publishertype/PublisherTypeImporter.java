package no.fdk.referencedata.adms.publishertype;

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
public class PublisherTypeImporter {


    private Model model;

    List<PublisherType> importFromSource() {
        model = ModelFactory.createDefaultModel();
        RDFUtils.readClasspathResource(model, "rdf/adms-publisher-type.ttl", Lang.TURTLE);

        List<Resource> concepts = model.listResourcesWithProperty(RDF.type, SKOS.Concept).toList();

        return concepts.stream()
                .map(PublisherTypeImporter::extractPublisherTypeFromModel)
                .sorted(Comparator.comparing(PublisherType::getUri))
                .collect(Collectors.toList());
    }

    Model getModel() {
        return model;
    }

    private static PublisherType extractPublisherTypeFromModel(Resource specResource) {
        Map<String, String> label = SkosMapper.extractLabels(specResource);

        return PublisherType.builder()
                .uri(specResource.getURI())
                .code(specResource.getProperty(SKOS.notation).getObject().toString())
                .label(label)
                .build();
    }
}
