package no.fdk.referencedata.digdir;

import lombok.RequiredArgsConstructor;
import no.fdk.referencedata.core.CodeListApi;
import no.fdk.referencedata.core.CodeListApis;
import no.fdk.referencedata.core.CodeListRepository;
import no.fdk.referencedata.core.HarvestableReferenceData;
import no.fdk.referencedata.core.ReferenceDataModule;
import no.fdk.referencedata.digdir.audiencetype.AudienceType;
import no.fdk.referencedata.digdir.audiencetype.AudienceTypeRepository;
import no.fdk.referencedata.digdir.audiencetype.AudienceTypeService;
import no.fdk.referencedata.digdir.audiencetype.AudienceTypes;
import no.fdk.referencedata.digdir.conceptsubjects.ConceptSubject;
import no.fdk.referencedata.digdir.conceptsubjects.ConceptSubjectRepository;
import no.fdk.referencedata.digdir.conceptsubjects.ConceptSubjectService;
import no.fdk.referencedata.digdir.conceptsubjects.ConceptSubjects;
import no.fdk.referencedata.digdir.evidencetype.EvidenceType;
import no.fdk.referencedata.digdir.evidencetype.EvidenceTypeRepository;
import no.fdk.referencedata.digdir.evidencetype.EvidenceTypeService;
import no.fdk.referencedata.digdir.evidencetype.EvidenceTypes;
import no.fdk.referencedata.digdir.legalresourcetype.LegalResourceType;
import no.fdk.referencedata.digdir.legalresourcetype.LegalResourceTypeRepository;
import no.fdk.referencedata.digdir.legalresourcetype.LegalResourceTypeService;
import no.fdk.referencedata.digdir.legalresourcetype.LegalResourceTypes;
import no.fdk.referencedata.digdir.qualitydimension.QualityDimension;
import no.fdk.referencedata.digdir.qualitydimension.QualityDimensionRepository;
import no.fdk.referencedata.digdir.qualitydimension.QualityDimensionService;
import no.fdk.referencedata.digdir.qualitydimension.QualityDimensions;
import no.fdk.referencedata.digdir.relationshipwithsourcetype.RelationshipWithSourceType;
import no.fdk.referencedata.digdir.relationshipwithsourcetype.RelationshipWithSourceTypeRepository;
import no.fdk.referencedata.digdir.relationshipwithsourcetype.RelationshipWithSourceTypeService;
import no.fdk.referencedata.digdir.relationshipwithsourcetype.RelationshipWithSourceTypes;
import no.fdk.referencedata.digdir.roletype.RoleType;
import no.fdk.referencedata.digdir.roletype.RoleTypeRepository;
import no.fdk.referencedata.digdir.roletype.RoleTypeService;
import no.fdk.referencedata.digdir.roletype.RoleTypes;
import no.fdk.referencedata.digdir.servicechanneltype.ServiceChannelType;
import no.fdk.referencedata.digdir.servicechanneltype.ServiceChannelTypeRepository;
import no.fdk.referencedata.digdir.servicechanneltype.ServiceChannelTypeService;
import no.fdk.referencedata.digdir.servicechanneltype.ServiceChannelTypes;
import no.fdk.referencedata.digdir.serviceoutputtype.ServiceOutputType;
import no.fdk.referencedata.digdir.serviceoutputtype.ServiceOutputTypeRepository;
import no.fdk.referencedata.digdir.serviceoutputtype.ServiceOutputTypeService;
import no.fdk.referencedata.digdir.serviceoutputtype.ServiceOutputTypes;
import no.fdk.referencedata.digdir.highvaluedatasettype.HighValueDatasetType;
import no.fdk.referencedata.digdir.highvaluedatasettype.HighValueDatasetTypeRepository;
import no.fdk.referencedata.digdir.highvaluedatasettype.HighValueDatasetTypeService;
import no.fdk.referencedata.digdir.highvaluedatasettype.HighValueDatasetTypes;
import no.fdk.referencedata.digdir.provenanceactivitytype.ProvenanceActivityType;
import no.fdk.referencedata.digdir.provenanceactivitytype.ProvenanceActivityTypeRepository;
import no.fdk.referencedata.digdir.provenanceactivitytype.ProvenanceActivityTypeService;
import no.fdk.referencedata.digdir.provenanceactivitytype.ProvenanceActivityTypes;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import static no.fdk.referencedata.core.HarvestCron.*;

@Configuration
@RequiredArgsConstructor
public class DigdirReferenceDataModules {

    private final ConceptSubjectService conceptSubjectService;
    private final ConceptSubjectRepository conceptSubjectRepository;
    private final EvidenceTypeService evidenceTypeService;
    private final EvidenceTypeRepository evidenceTypeRepository;
    private final ServiceChannelTypeService serviceChannelTypeService;
    private final ServiceChannelTypeRepository serviceChannelTypeRepository;
    private final RoleTypeService roleTypeService;
    private final RoleTypeRepository roleTypeRepository;
    private final AudienceTypeService audienceTypeService;
    private final AudienceTypeRepository audienceTypeRepository;
    private final RelationshipWithSourceTypeService relationshipWithSourceTypeService;
    private final RelationshipWithSourceTypeRepository relationshipWithSourceTypeRepository;
    private final QualityDimensionService qualityDimensionService;
    private final QualityDimensionRepository qualityDimensionRepository;
    private final LegalResourceTypeService legalResourceTypeService;
    private final LegalResourceTypeRepository legalResourceTypeRepository;
    private final ServiceOutputTypeService serviceOutputTypeService;
    private final ServiceOutputTypeRepository serviceOutputTypeRepository;
    private final HighValueDatasetTypeService highValueDatasetTypeService;
    private final HighValueDatasetTypeRepository highValueDatasetTypeRepository;
    private final ProvenanceActivityTypeService provenanceActivityTypeService;
    private final ProvenanceActivityTypeRepository provenanceActivityTypeRepository;

    @Bean
    public ReferenceDataModule conceptSubjectModule() {
        return module("concept-subject", conceptSubjectService, conceptSubjectApi(), CRON_CONCEPT_SUBJECT);
    }

    @Bean
    public CodeListApi<ConceptSubject> conceptSubjectApi() {
        return CodeListApis.standard(
                "/digdir/concept-subjects",
                CodeListRepository.of(conceptSubjectRepository::findAll, conceptSubjectRepository::findByCode),
                CodeListApis.sortByUri(ConceptSubject::getUri),
                list -> ConceptSubjects.builder().conceptSubjects(list).build(),
                conceptSubjectService::getRdf,
                ConceptSubject.class);
    }

    @Bean
    public ReferenceDataModule evidenceTypeModule() {
        return module("evidence-type", evidenceTypeService, evidenceTypeApi(), CRON_EVIDENCE_TYPE);
    }

    @Bean
    public CodeListApi<EvidenceType> evidenceTypeApi() {
        return CodeListApis.standard(
                "/digdir/evidence-types",
                CodeListRepository.of(evidenceTypeRepository::findAll, evidenceTypeRepository::findByCode),
                CodeListApis.sortByUri(EvidenceType::getUri),
                list -> EvidenceTypes.builder().evidenceTypes(list).build(),
                evidenceTypeService::getRdf,
                EvidenceType.class);
    }

    @Bean
    public ReferenceDataModule serviceChannelTypeModule() {
        return module("service-channel-type", serviceChannelTypeService, serviceChannelTypeApi(), CRON_SERVICE_CHANNEL_TYPE);
    }

    @Bean
    public CodeListApi<ServiceChannelType> serviceChannelTypeApi() {
        return CodeListApis.standard(
                "/digdir/service-channel-types",
                CodeListRepository.of(serviceChannelTypeRepository::findAll, serviceChannelTypeRepository::findByCode),
                CodeListApis.sortByUri(ServiceChannelType::getUri),
                list -> ServiceChannelTypes.builder().serviceChannelTypes(list).build(),
                serviceChannelTypeService::getRdf,
                ServiceChannelType.class);
    }

    @Bean
    public ReferenceDataModule roleTypeModule() {
        return module("role-type", roleTypeService, roleTypeApi(), CRON_ROLE_TYPE);
    }

    @Bean
    public CodeListApi<RoleType> roleTypeApi() {
        return CodeListApis.standard(
                "/digdir/role-types",
                CodeListRepository.of(roleTypeRepository::findAll, roleTypeRepository::findByCode),
                CodeListApis.sortByUri(RoleType::getUri),
                list -> RoleTypes.builder().roleTypes(list).build(),
                roleTypeService::getRdf,
                RoleType.class);
    }

    @Bean
    public ReferenceDataModule audienceTypeModule() {
        return module("audience-type", audienceTypeService, audienceTypeApi(), CRON_AUDIENCE_TYPE);
    }

    @Bean
    public CodeListApi<AudienceType> audienceTypeApi() {
        return CodeListApis.standard(
                "/digdir/audience-types",
                CodeListRepository.of(audienceTypeRepository::findAll, audienceTypeRepository::findByCode),
                CodeListApis.sortByUri(AudienceType::getUri),
                list -> AudienceTypes.builder().audienceTypes(list).build(),
                audienceTypeService::getRdf,
                AudienceType.class);
    }

    @Bean
    public ReferenceDataModule relationshipWithSourceTypeModule() {
        return module("relationship-with-source-type", relationshipWithSourceTypeService, relationshipWithSourceTypeApi(), CRON_RELATIONSHIP_WITH_SOURCE_TYPE);
    }

    @Bean
    public CodeListApi<RelationshipWithSourceType> relationshipWithSourceTypeApi() {
        return CodeListApis.standard(
                "/digdir/relationship-with-source-types",
                CodeListRepository.of(
                        relationshipWithSourceTypeRepository::findAll,
                        relationshipWithSourceTypeRepository::findByCode),
                CodeListApis.sortByUri(RelationshipWithSourceType::getUri),
                list -> RelationshipWithSourceTypes.builder().relationshipWithSourceTypes(list).build(),
                relationshipWithSourceTypeService::getRdf,
                RelationshipWithSourceType.class);
    }

    @Bean
    public ReferenceDataModule qualityDimensionModule() {
        return module("quality-dimension", qualityDimensionService, qualityDimensionApi(), CRON_QUALITY_DIMENSION);
    }

    @Bean
    public CodeListApi<QualityDimension> qualityDimensionApi() {
        return CodeListApis.standard(
                "/digdir/quality-dimensions",
                CodeListRepository.of(qualityDimensionRepository::findAll, qualityDimensionRepository::findByCode),
                CodeListApis.sortByUri(QualityDimension::getUri),
                list -> QualityDimensions.builder().qualityDimensions(list).build(),
                qualityDimensionService::getRdf,
                QualityDimension.class);
    }

    @Bean
    public ReferenceDataModule legalResourceTypeModule() {
        return module("legal-resource-type", legalResourceTypeService, legalResourceTypeApi(), CRON_LEGAL_RESOURCE_TYPE);
    }

    @Bean
    public CodeListApi<LegalResourceType> legalResourceTypeApi() {
        return CodeListApis.standard(
                "/digdir/legal-resource-types",
                CodeListRepository.of(legalResourceTypeRepository::findAll, legalResourceTypeRepository::findByCode),
                CodeListApis.sortByUri(LegalResourceType::getUri),
                list -> LegalResourceTypes.builder().legalResourceTypes(list).build(),
                legalResourceTypeService::getRdf,
                LegalResourceType.class);
    }

    @Bean
    public ReferenceDataModule serviceOutputTypeModule() {
        return module("service-output-type", serviceOutputTypeService, serviceOutputTypeApi(), CRON_SERVICE_OUTPUT_TYPE);
    }

    @Bean
    public CodeListApi<ServiceOutputType> serviceOutputTypeApi() {
        return CodeListApis.standard(
                "/digdir/service-output-types",
                CodeListRepository.of(serviceOutputTypeRepository::findAll, serviceOutputTypeRepository::findByCode),
                CodeListApis.sortByUri(ServiceOutputType::getUri),
                list -> ServiceOutputTypes.builder().serviceOutputTypes(list).build(),
                serviceOutputTypeService::getRdf,
                ServiceOutputType.class);
    }

    @Bean
    public ReferenceDataModule highValueDatasetTypeModule() {
        return module("high-value-dataset-type", highValueDatasetTypeService, highValueDatasetTypeApi(), CRON_HIGH_VALUE_DATASET_TYPE);
    }

    @Bean
    public CodeListApi<HighValueDatasetType> highValueDatasetTypeApi() {
        return CodeListApis.standard(
                "/digdir/high-value-dataset-types",
                CodeListRepository.of(highValueDatasetTypeRepository::findAll, highValueDatasetTypeRepository::findByCode),
                CodeListApis.sortByUri(HighValueDatasetType::getUri),
                list -> HighValueDatasetTypes.builder().highValueDatasetTypes(list).build(),
                highValueDatasetTypeService::getRdf,
                HighValueDatasetType.class);
    }

    @Bean
    public ReferenceDataModule provenanceActivityTypeModule() {
        return module("provenance-activity-type", provenanceActivityTypeService, provenanceActivityTypeApi(), CRON_PROVENANCE_ACTIVITY_TYPE);
    }

    @Bean
    public CodeListApi<ProvenanceActivityType> provenanceActivityTypeApi() {
        return CodeListApis.standard(
                "/digdir/provenance-activity-types",
                CodeListRepository.of(provenanceActivityTypeRepository::findAll, provenanceActivityTypeRepository::findByCode),
                CodeListApis.sortByUri(ProvenanceActivityType::getUri),
                list -> ProvenanceActivityTypes.builder().provenanceActivityTypes(list).build(),
                provenanceActivityTypeService::getRdf,
                ProvenanceActivityType.class);
    }

    private static ReferenceDataModule module(String id, HarvestableReferenceData service, CodeListApi<?> api, String cron) {
        return new ReferenceDataModule(id, service, api, cron);
    }
}
