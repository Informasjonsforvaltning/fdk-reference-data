package no.fdk.referencedata.openlicences;

import no.fdk.referencedata.rdf.RDFUtils;
import org.apache.jena.riot.Lang;

import no.fdk.referencedata.rdf.SkosMapper;

import no.fdk.referencedata.vocabulary.AT;
import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.ModelFactory;
import org.apache.jena.rdf.model.Resource;
import org.apache.jena.vocabulary.DCTerms;
import org.apache.jena.vocabulary.RDF;
import org.apache.jena.vocabulary.SKOS;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class OpenLicenseImporter {


    private Model model;

    List<OpenLicense> importFromSource() {
        model = ModelFactory.createDefaultModel();
        RDFUtils.readClasspathResource(model, "rdf/open-licenses.ttl", Lang.TURTLE);

        List<Resource> concepts = model.listResourcesWithProperty(RDF.type, SKOS.Concept).toList();

        return concepts.stream()
                .map(OpenLicenseImporter::extractOpenLicenseFromModel)
                .sorted(Comparator.comparing(OpenLicense::getUri))
                .collect(Collectors.toList());
    }

    Model getModel() {
        return model;
    }

    private static OpenLicense extractOpenLicenseFromModel(Resource specResource) {
        Map<String, String> label = SkosMapper.extractLabels(specResource);

        String isReplacedBy;
        try {
            isReplacedBy = specResource.getProperty(DCTerms.isReplacedBy).getObject().toString();
        } catch (Exception ex) {
            isReplacedBy = null;
        }

        return OpenLicense.builder()
                .uri(specResource.getURI())
                .code(specResource.getProperty(AT.authorityCode).getObject().toString())
                .isReplacedBy(isReplacedBy)
                .label(label)
                .build();
    }
}
