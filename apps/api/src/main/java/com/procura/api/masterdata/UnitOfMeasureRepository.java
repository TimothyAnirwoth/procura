package com.procura.api.masterdata;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UnitOfMeasureRepository extends JpaRepository<UnitOfMeasure, UUID> {
    List<UnitOfMeasure> findAllByOrganizationIdOrderByName(UUID organizationId);
    Optional<UnitOfMeasure> findByOrganizationIdAndId(UUID organizationId, UUID id);
}
