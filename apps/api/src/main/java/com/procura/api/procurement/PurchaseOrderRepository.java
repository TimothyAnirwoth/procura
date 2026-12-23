package com.procura.api.procurement;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, UUID> {
    List<PurchaseOrder> findAllByOrganizationIdOrderByCreatedAtDesc(UUID organizationId);
    Optional<PurchaseOrder> findByOrganizationIdAndId(UUID organizationId, UUID id);
    Optional<PurchaseOrder> findByOrganizationIdAndRequisitionId(UUID organizationId, UUID requisitionId);
    boolean existsByOrganizationIdAndRequisitionId(UUID organizationId, UUID requisitionId);
    boolean existsByOrganizationIdAndPurchaseOrderNumber(UUID organizationId, String purchaseOrderNumber);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from PurchaseOrder p where p.organization.id = :organizationId and p.id = :id")
    Optional<PurchaseOrder> findForUpdate(
            @Param("organizationId") UUID organizationId, @Param("id") UUID id);
}
