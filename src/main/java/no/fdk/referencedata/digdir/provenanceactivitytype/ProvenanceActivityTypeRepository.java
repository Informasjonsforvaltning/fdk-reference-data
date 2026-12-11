package no.fdk.referencedata.digdir.provenanceactivitytype;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProvenanceActivityTypeRepository extends JpaRepository<ProvenanceActivityType, String> {
    Optional<ProvenanceActivityType> findByCode(String code);
}
