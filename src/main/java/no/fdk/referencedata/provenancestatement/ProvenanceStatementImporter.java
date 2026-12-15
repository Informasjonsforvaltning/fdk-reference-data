package no.fdk.referencedata.provenancestatement;

import no.fdk.referencedata.rdf.RDFUtils;
import org.apache.jena.riot.Lang;

import no.fdk.referencedata.rdf.SkosMapper;

import no.fdk.referencedata.vocabulary.AT;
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
public class ProvenanceStatementImporter {


    private Model model;

    List<ProvenanceStatement> importFromSource() {
        model = ModelFactory.createDefaultModel();
        RDFUtils.readClasspathResource(model, "rdf/provenance.ttl", Lang.TURTLE);

        List<Resource> concepts = model.listResourcesWithProperty(RDF.type, SKOS.Concept).toList();

        return concepts.stream()
                .map(ProvenanceStatementImporter::extractProvenanceStatementFromModel)
                .sorted(Comparator.comparing(ProvenanceStatement::getUri))
                .collect(Collectors.toList());
    }

    Model getModel() {
        return model;
    }

    private static ProvenanceStatement extractProvenanceStatementFromModel(Resource specResource) {
        Map<String, String> label = SkosMapper.extractLabels(specResource);

        return ProvenanceStatement.builder()
                .uri(specResource.getURI())
                .code(specResource.getProperty(AT.authorityCode).getObject().toString())
                .label(label)
                .build();
    }
}
