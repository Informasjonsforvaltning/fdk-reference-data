package no.fdk.referencedata.digdir.provenanceactivitytype;

import no.fdk.referencedata.core.HarvestableReferenceData;
import no.fdk.referencedata.core.HarvestResult;
import no.fdk.referencedata.core.ReferenceDataServiceSupport;

import org.apache.jena.riot.RDFFormat;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProvenanceActivityTypeService implements HarvestableReferenceData {
    private final String dbSourceID = "provenance-activity-types-source";

    private final ProvenanceActivityTypeHarvester provenanceActivityTypeHarvester;

    private final ProvenanceActivityTypeRepository provenanceActivityTypeRepository;

    private final ReferenceDataServiceSupport support;

    @Autowired
    public ProvenanceActivityTypeService(
            ProvenanceActivityTypeHarvester provenanceActivityTypeHarvester,
            ProvenanceActivityTypeRepository provenanceActivityTypeRepository,
            ReferenceDataServiceSupport support) {
        this.provenanceActivityTypeHarvester = provenanceActivityTypeHarvester;
        this.provenanceActivityTypeRepository = provenanceActivityTypeRepository;
        this.support = support;
    }

    @Override
    public boolean firstTime() {
        return support.firstTime(provenanceActivityTypeRepository);
    }

    public String getRdf(RDFFormat rdfFormat) {
        return support.getRdf(dbSourceID, rdfFormat);
    }

    @Override
    public HarvestResult harvestAndSave() {
        return support.harvestAndSave(provenanceActivityTypeHarvester, provenanceActivityTypeRepository, dbSourceID, "provenance-activity-type");
    }
}
