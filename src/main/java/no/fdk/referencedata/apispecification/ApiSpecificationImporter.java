package no.fdk.referencedata.apispecification;

import no.fdk.referencedata.rdf.RDFUtils;
import org.apache.jena.riot.Lang;

import no.fdk.referencedata.rdf.SkosMapper;

import org.apache.jena.rdf.model.*;
import org.apache.jena.vocabulary.DC;
import org.apache.jena.vocabulary.DCTerms;
import org.apache.jena.vocabulary.RDF;
import org.apache.jena.vocabulary.SKOS;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class ApiSpecificationImporter {


    private Model model;

    List<ApiSpecification> importFromSource() {
        model = ModelFactory.createDefaultModel();
        RDFUtils.readClasspathResource(model, "rdf/api-specification-skos.ttl", Lang.TURTLE);

        List<Resource> concepts = model.listResourcesWithProperty(RDF.type, SKOS.Concept).toList();

        // Extract the theme tree with words.
        return concepts.stream()
                .map(ApiSpecificationImporter::extractApiSpecificationFromModel)
                .sorted(Comparator.comparing(ApiSpecification::getUri))
                .collect(Collectors.toList());
    }

    Model getModel() {
        return model;
    }

    private static ApiSpecification extractApiSpecificationFromModel(Resource specResource) {
        Map<String, String> label = SkosMapper.extractLabels(specResource);

        return ApiSpecification.builder()
                .uri(specResource.getURI())
                .code(specResource.getProperty(DC.identifier).getObject().toString())
                .source(specResource.getProperty(DCTerms.source).getResource().getURI())
                .label(label)
                .build();
    }
}
