package no.fdk.referencedata.schema.dayofweek;

import no.fdk.referencedata.rdf.RDFUtils;
import org.apache.jena.riot.Lang;

import no.fdk.referencedata.rdf.SkosMapper;

import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.ModelFactory;
import org.apache.jena.rdf.model.Resource;
import org.apache.jena.vocabulary.RDF;
import org.apache.jena.vocabulary.RDFS;
import org.apache.jena.vocabulary.SchemaDO;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DayOfWeekImporter {

    private Model model;

    List<DayOfWeek> importFromSource() {
        model = ModelFactory.createDefaultModel();
        RDFUtils.readClasspathResource(model, "rdf/schema-day-of-week.ttl", Lang.TURTLE);

        List<Resource> weekDays = model.listResourcesWithProperty(RDF.type, SchemaDO.DayOfWeek).toList();

        return weekDays.stream()
                .map(DayOfWeekImporter::extractDayOfWeekFromModel)
                .sorted(Comparator.comparing(DayOfWeek::getUri))
                .collect(Collectors.toList());
    }

    Model getModel() {
        return model;
    }

    private static DayOfWeek extractDayOfWeekFromModel(Resource specResource) {
        Map<String, String> label = SkosMapper.extractLabels(specResource);

        return DayOfWeek.builder()
                .uri(specResource.getURI())
                .code(specResource.getProperty(RDFS.label).getObject().toString())
                .label(label)
                .build();
    }
}
