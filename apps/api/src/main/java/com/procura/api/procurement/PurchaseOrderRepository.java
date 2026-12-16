package com.procura.api.procurement;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, UUID> {
    List<PurchaseOrder> findAllByOrganizationIdOrderByCreatedAtDesc(UUID organizationId);
    Optional<PurchaseOrder> findByOrganizationIdAndId(UUID organizationId, UUID id);
    Optional<PurchaseOrder> findByOrganizationIdAndRequisitionId(UUID organizationId, UUID requisitionId);
    boolean existsByOrganizationIdAndPurchaseOrderNumber(UUID organizationId, String purchaseOrderNumber);
}
