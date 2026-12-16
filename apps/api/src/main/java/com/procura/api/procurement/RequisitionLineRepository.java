package com.procura.api.procurement;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface RequisitionLineRepository extends JpaRepository<RequisitionLine, UUID> {
    List<RequisitionLine> findAllByOrganizationIdAndRequisitionId(UUID organizationId, UUID requisitionId);
}
