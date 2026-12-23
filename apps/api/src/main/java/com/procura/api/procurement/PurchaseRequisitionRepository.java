package com.procura.api.procurement;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PurchaseRequisitionRepository extends JpaRepository<PurchaseRequisition, UUID> {
    List<PurchaseRequisition> findAllByOrganizationIdOrderByCreatedAtDesc(UUID organizationId);
    Optional<PurchaseRequisition> findByOrganizationIdAndId(UUID organizationId, UUID id);
    boolean existsByOrganizationIdAndRequisitionNumber(UUID organizationId, String requisitionNumber);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from PurchaseRequisition r where r.organization.id = :organizationId and r.id = :id")
    Optional<PurchaseRequisition> findForUpdate(
            @Param("organizationId") UUID organizationId, @Param("id") UUID id);
}
