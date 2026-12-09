package no.fdk.referencedata.digdir.provenanceactivitytype;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class ProvenanceActivityTypes {
    List<ProvenanceActivityType> provenanceActivityTypes;
}
