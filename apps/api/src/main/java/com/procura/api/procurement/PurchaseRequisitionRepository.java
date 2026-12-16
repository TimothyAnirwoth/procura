package com.procura.api.procurement;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PurchaseRequisitionRepository extends JpaRepository<PurchaseRequisition, UUID> {
    List<PurchaseRequisition> findAllByOrganizationIdOrderByCreatedAtDesc(UUID organizationId);
    Optional<PurchaseRequisition> findByOrganizationIdAndId(UUID organizationId, UUID id);
    boolean existsByOrganizationIdAndRequisitionNumber(UUID organizationId, String requisitionNumber);
}
