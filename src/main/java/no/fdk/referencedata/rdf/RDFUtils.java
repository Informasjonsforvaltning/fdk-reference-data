package no.fdk.referencedata.rdf;

import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.RDFNode;
import org.apache.jena.rdf.model.Resource;
import org.apache.jena.riot.Lang;
import org.apache.jena.riot.RDFDataMgr;
import org.apache.jena.riot.RDFFormat;
import org.apache.jena.vocabulary.SKOS;

import java.io.IOException;
import java.io.InputStream;
import java.io.StringWriter;
import java.io.UncheckedIOException;
import java.util.Collection;
import java.util.List;

public class RDFUtils {

    /** Reads an RDF file from the classpath into the given model. */
    public static Model readClasspathResource(Model model, String path, Lang lang) {
        try (InputStream in = RDFUtils.class.getClassLoader().getResourceAsStream(path)) {
            if (in == null) {
                throw new IllegalStateException("Classpath resource not found: " + path);
            }
            RDFDataMgr.read(model, in, lang);
            return model;
        } catch (IOException e) {
            throw new UncheckedIOException("Unable to read classpath resource: " + path, e);
        }
    }

    public static String modelToResponse(Model m, RDFFormat rdfFormat) {
        StringWriter stringWriter = new StringWriter();
        RDFDataMgr.write(stringWriter, m, rdfFormat) ;
        return stringWriter.toString();
    }

    private static String getKeywordFromURI(String uri) {
        return uri.substring(uri.lastIndexOf('/') + 1);
    }

    public static List<String> generateThemePaths(Model m, Resource theme) {
        String keyword = getKeywordFromURI(theme.getURI());
        List<Resource> parents = m.listObjectsOfProperty(theme, SKOS.broader)
                .mapWith(RDFNode::asResource)
                .toList();
        if (parents.isEmpty()) {
            return List.of(keyword);
        } else {
            return parents.stream()
                    .map(parent -> generateThemePaths(m, parent))
                    .flatMap(Collection::stream)
                    .map(parentPath -> parentPath + "/" + keyword)
                    .toList();
        }
    }

}
