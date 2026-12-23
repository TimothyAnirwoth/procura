package com.procura.api.procurement;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.procura.api.identity.UserAccount;
import com.procura.api.identity.UserAccountRepository;
import com.procura.api.masterdata.Department;
import com.procura.api.masterdata.DepartmentRepository;
import com.procura.api.masterdata.Item;
import com.procura.api.masterdata.ItemRepository;
import com.procura.api.organization.MembershipStatus;
import com.procura.api.organization.Organization;
import com.procura.api.organization.OrganizationMembership;
import com.procura.api.organization.OrganizationMembershipRepository;
import com.procura.api.organization.OrganizationRepository;

@Service
public class ProcurementWorkflowService {
    private final OrganizationRepository organizationRepository;
    private final OrganizationMembershipRepository membershipRepository;
    private final UserAccountRepository userAccountRepository;
    private final DepartmentRepository departmentRepository;
    private final ItemRepository itemRepository;
    private final PurchaseRequisitionRepository requisitionRepository;
    private final ApprovalDecisionRepository approvalDecisionRepository;

    public ProcurementWorkflowService(
            OrganizationRepository organizationRepository,
            OrganizationMembershipRepository membershipRepository,
            UserAccountRepository userAccountRepository,
            DepartmentRepository departmentRepository,
            ItemRepository itemRepository,
            PurchaseRequisitionRepository requisitionRepository,
            ApprovalDecisionRepository approvalDecisionRepository) {
        this.organizationRepository = organizationRepository;
        this.membershipRepository = membershipRepository;
        this.userAccountRepository = userAccountRepository;
        this.departmentRepository = departmentRepository;
        this.itemRepository = itemRepository;
        this.requisitionRepository = requisitionRepository;
        this.approvalDecisionRepository = approvalDecisionRepository;
    }

    @Transactional
    public PurchaseRequisition createDraft(
            UUID organizationId, UUID actorUserId, UUID departmentId,
            String requisitionNumber, String justification) {
        Organization organization = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new IllegalArgumentException("Organization not found."));
        OrganizationMembership membership = requirePermission(
                organizationId, actorUserId, "requisition.create");
        Department department = departmentRepository.findByOrganizationIdAndId(organizationId, departmentId)
                .orElseThrow(() -> new IllegalArgumentException("Department not found in this organization."));
        if (requisitionRepository.existsByOrganizationIdAndRequisitionNumber(organizationId, requisitionNumber)) {
            throw new IllegalArgumentException("Requisition number already exists in this organization.");
        }
        return requisitionRepository.save(new PurchaseRequisition(
                organization, department, membership.getUser(), requisitionNumber, justification));
    }

    @Transactional
    public PurchaseRequisition addLine(
            UUID organizationId, UUID requisitionId, UUID actorUserId, UUID itemId,
            String description, java.math.BigDecimal quantity, java.math.BigDecimal estimatedUnitCost) {
        requirePermission(organizationId, actorUserId, "requisition.create");
        PurchaseRequisition requisition = requisitionRepository.findForUpdate(organizationId, requisitionId)
                .orElseThrow(() -> new IllegalArgumentException("Requisition not found in this organization."));
        Item item = itemId == null ? null : itemRepository.findByOrganizationIdAndId(organizationId, itemId)
                .orElseThrow(() -> new IllegalArgumentException("Item not found in this organization."));
        requisition.addLine(new RequisitionLine(
                requisition.getOrganization(), item, description, quantity, estimatedUnitCost));
        return requisition;
    }

    @Transactional
    public PurchaseRequisition submit(UUID organizationId, UUID requisitionId, UUID actorUserId) {
        requirePermission(organizationId, actorUserId, "requisition.submit");
        PurchaseRequisition requisition = requisitionRepository.findForUpdate(organizationId, requisitionId)
                .orElseThrow(() -> new IllegalArgumentException("Requisition not found in this organization."));
        requisition.submit();
        return requisition;
    }

    @Transactional
    public ApprovalDecision decide(
            UUID organizationId, UUID requisitionId, UUID actorUserId,
            ApprovalDecisionType decision, String comment) {
        requirePermission(organizationId, actorUserId, "requisition.approve");
        PurchaseRequisition requisition = requisitionRepository.findForUpdate(organizationId, requisitionId)
                .orElseThrow(() -> new IllegalArgumentException("Requisition not found in this organization."));
        if (requisition.getRequester().getId().equals(actorUserId)) {
            throw new IllegalStateException("A requester cannot approve or reject their own requisition.");
        }
        requisition.recordDecision(decision);
        UserAccount approver = userAccountRepository.findById(actorUserId)
                .orElseThrow(() -> new IllegalArgumentException("Approver account not found."));
        ApprovalDecision approval = new ApprovalDecision(
                requisition.getOrganization(), requisition, approver, decision, comment);
        return approvalDecisionRepository.save(approval);
    }

    private OrganizationMembership requirePermission(
            UUID organizationId, UUID actorUserId, String permissionCode) {
        OrganizationMembership membership = membershipRepository
                .findByOrganizationIdAndUserId(organizationId, actorUserId)
                .filter(value -> value.getStatus() == MembershipStatus.ACTIVE)
                .orElseThrow(() -> new SecurityException("An active organization membership is required."));
        boolean allowed = membership.getRoles().stream()
                .flatMap(role -> role.getPermissions().stream())
                .anyMatch(permission -> permissionCode.equals(permission.getCode()));
        if (!allowed) {
            throw new SecurityException("Missing required permission: " + permissionCode);
        }
        return membership;
    }
}
