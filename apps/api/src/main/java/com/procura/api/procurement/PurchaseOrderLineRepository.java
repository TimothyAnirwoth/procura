package com.procura.api.procurement;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PurchaseOrderLineRepository extends JpaRepository<PurchaseOrderLine, UUID> {
    List<PurchaseOrderLine> findAllByOrganizationIdAndPurchaseOrderId(UUID organizationId, UUID purchaseOrderId);
}
