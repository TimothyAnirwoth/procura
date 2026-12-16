package com.procura.api.procurement;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ApprovalDecisionRepository extends JpaRepository<ApprovalDecision, UUID> {
    List<ApprovalDecision> findAllByOrganizationIdAndRequisitionIdOrderByDecidedAtAsc(
            UUID organizationId, UUID requisitionId);
}
