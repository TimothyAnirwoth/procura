package com.procura.api.procurement;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.procura.api.identity.UserAccount;
import com.procura.api.identity.UserAccountRepository;
import com.procura.api.identity.UserAccountStatus;
import com.procura.api.masterdata.Department;
import com.procura.api.masterdata.DepartmentRepository;
import com.procura.api.masterdata.Item;
import com.procura.api.masterdata.ItemRepository;
import com.procura.api.masterdata.Supplier;
import com.procura.api.masterdata.SupplierRepository;
import com.procura.api.masterdata.SupplierStatus;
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
    private final SupplierRepository supplierRepository;
    private final PurchaseRequisitionRepository requisitionRepository;
    private final ApprovalDecisionRepository approvalDecisionRepository;
    private final PurchaseOrderRepository purchaseOrderRepository;

    public ProcurementWorkflowService(
            OrganizationRepository organizationRepository,
            OrganizationMembershipRepository membershipRepository,
            UserAccountRepository userAccountRepository,
            DepartmentRepository departmentRepository,
            ItemRepository itemRepository,
            SupplierRepository supplierRepository,
            PurchaseRequisitionRepository requisitionRepository,
            ApprovalDecisionRepository approvalDecisionRepository,
            PurchaseOrderRepository purchaseOrderRepository) {
        this.organizationRepository = organizationRepository;
        this.membershipRepository = membershipRepository;
        this.userAccountRepository = userAccountRepository;
        this.departmentRepository = departmentRepository;
        this.itemRepository = itemRepository;
        this.supplierRepository = supplierRepository;
        this.requisitionRepository = requisitionRepository;
        this.approvalDecisionRepository = approvalDecisionRepository;
        this.purchaseOrderRepository = purchaseOrderRepository;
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
            String description, BigDecimal quantity, BigDecimal estimatedUnitCost) {
        requirePermission(organizationId, actorUserId, "requisition.create");
        PurchaseRequisition requisition = requisitionRepository.findForUpdate(organizationId, requisitionId)
                .orElseThrow(() -> new IllegalArgumentException("Requisition not found in this organization."));
        Item item = itemId == null ? null : itemRepository.findByOrganizationIdAndId(organizationId, itemId)
                .orElseThrow(() -> new IllegalArgumentException("Item not found in this organization."));
        requisition.addLine(new RequisitionLine(
                requisition.getOrganization(), item, description, quantity, estimatedUnitCost));
        return requisitionRepository.saveAndFlush(requisition);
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
        if (decision == null) {
            throw new IllegalArgumentException("An approval decision is required.");
        }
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

    @Transactional
    public PurchaseOrder createPurchaseOrder(
            UUID organizationId, UUID requisitionId, UUID actorUserId, UUID supplierId,
            String purchaseOrderNumber, String currencyCode, LocalDate orderDate,
            String deliveryAddress, String notes, List<PurchaseOrderLinePrice> linePrices) {
        requirePermission(organizationId, actorUserId, "purchase_order.manage");
        PurchaseRequisition requisition = requisitionRepository.findForUpdate(organizationId, requisitionId)
                .orElseThrow(() -> new IllegalArgumentException("Requisition not found in this organization."));
        if (requisition.getStatus() != RequisitionStatus.APPROVED) {
            throw new IllegalStateException("Purchase orders can only be created from approved requisitions.");
        }
        if (purchaseOrderRepository.existsByOrganizationIdAndRequisitionId(organizationId, requisitionId)) {
            throw new IllegalStateException("A purchase order already exists for this requisition.");
        }
        Supplier supplier = supplierRepository.findByOrganizationIdAndId(organizationId, supplierId)
                .filter(value -> value.getStatus() == SupplierStatus.ACTIVE)
                .orElseThrow(() -> new IllegalArgumentException("Active supplier not found in this organization."));
        if (purchaseOrderNumber == null || purchaseOrderNumber.isBlank()
                || purchaseOrderNumber.length() > 50
                || purchaseOrderRepository.existsByOrganizationIdAndPurchaseOrderNumber(
                        organizationId, purchaseOrderNumber)) {
            throw new IllegalArgumentException("Purchase order number is invalid or already in use.");
        }
        if (currencyCode == null || !currencyCode.matches("[A-Z]{3}")) {
            throw new IllegalArgumentException("Currency code must be three uppercase letters.");
        }
        if (linePrices == null || linePrices.size() != requisition.getLines().size()) {
            throw new IllegalArgumentException("A supplier unit price is required for every requisition line.");
        }
        Map<UUID, BigDecimal> pricesByLine = new HashMap<>();
        for (PurchaseOrderLinePrice price : linePrices) {
            if (price == null || price.requisitionLineId() == null || price.unitPrice() == null
                    || price.unitPrice().signum() < 0
                    || pricesByLine.putIfAbsent(price.requisitionLineId(), price.unitPrice()) != null) {
                throw new IllegalArgumentException("Supplier line prices must be valid and unique.");
            }
        }
        PurchaseOrder order = new PurchaseOrder(requisition.getOrganization(), requisition, supplier,
                purchaseOrderNumber, currencyCode, orderDate, deliveryAddress, notes);
        for (RequisitionLine requisitionLine : requisition.getLines()) {
            BigDecimal unitPrice = pricesByLine.get(requisitionLine.getId());
            if (unitPrice == null) {
                throw new IllegalArgumentException("A supplier unit price is missing for a requisition line.");
            }
            order.addLine(new PurchaseOrderLine(requisition.getOrganization(), requisitionLine.getItem(),
                    requisitionLine.getDescription(), requisitionLine.getQuantity(), unitPrice));
        }
        return purchaseOrderRepository.save(order);
    }

    @Transactional
    public PurchaseOrder issuePurchaseOrder(UUID organizationId, UUID purchaseOrderId, UUID actorUserId) {
        requirePermission(organizationId, actorUserId, "purchase_order.manage");
        PurchaseOrder order = purchaseOrderRepository.findForUpdate(organizationId, purchaseOrderId)
                .orElseThrow(() -> new IllegalArgumentException("Purchase order not found in this organization."));
        order.issue();
        return order;
    }

    @Transactional
    public PurchaseOrder cancelPurchaseOrder(UUID organizationId, UUID purchaseOrderId, UUID actorUserId) {
        requirePermission(organizationId, actorUserId, "purchase_order.manage");
        PurchaseOrder order = purchaseOrderRepository.findForUpdate(organizationId, purchaseOrderId)
                .orElseThrow(() -> new IllegalArgumentException("Purchase order not found in this organization."));
        order.cancel();
        return order;
    }

    private OrganizationMembership requirePermission(
            UUID organizationId, UUID actorUserId, String permissionCode) {
        OrganizationMembership membership = membershipRepository
                .findByOrganizationIdAndUserId(organizationId, actorUserId)
                .filter(value -> value.getStatus() == MembershipStatus.ACTIVE)
                .filter(value -> value.getUser().getStatus() == UserAccountStatus.ACTIVE)
                .orElseThrow(() -> new SecurityException("An active user account and organization membership are required."));
        boolean allowed = membership.getRoles().stream()
                .flatMap(role -> role.getPermissions().stream())
                .anyMatch(permission -> permissionCode.equals(permission.getCode()));
        if (!allowed) {
            throw new SecurityException("Missing required permission: " + permissionCode);
        }
        return membership;
    }
}
