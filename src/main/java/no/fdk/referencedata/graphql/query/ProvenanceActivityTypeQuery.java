package no.fdk.referencedata.graphql.query;

import lombok.RequiredArgsConstructor;
import no.fdk.referencedata.core.CodeListQuerySupport;
import no.fdk.referencedata.digdir.provenanceactivitytype.ProvenanceActivityType;
import no.fdk.referencedata.digdir.provenanceactivitytype.ProvenanceActivityTypeRepository;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class ProvenanceActivityTypeQuery {

    private final ProvenanceActivityTypeRepository provenanceActivityTypeRepository;
    private final CodeListQuerySupport support;

    @QueryMapping
    public List<ProvenanceActivityType> provenanceActivityTypes() {
        return support.allSortedByUri(provenanceActivityTypeRepository, ProvenanceActivityType::getUri);
    }

    @QueryMapping
    public ProvenanceActivityType provenanceActivityTypeByCode(@Argument String code) {
        return support.byCode(provenanceActivityTypeRepository::findByCode, code);
    }
}
