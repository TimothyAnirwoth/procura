package com.procura.api.procurement;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.procura.api.access.RoleRepository;
import com.procura.api.identity.UserAccount;
import com.procura.api.identity.UserAccountRepository;
import com.procura.api.masterdata.Department;
import com.procura.api.masterdata.DepartmentRepository;
import com.procura.api.masterdata.Supplier;
import com.procura.api.masterdata.SupplierRepository;
import com.procura.api.organization.Organization;
import com.procura.api.organization.OrganizationMembership;
import com.procura.api.organization.OrganizationMembershipRepository;
import com.procura.api.organization.OrganizationRepository;

@SpringBootTest
@Transactional
class ProcurementWorkflowServiceTest {
    @Autowired private ProcurementWorkflowService workflowService;
    @Autowired private OrganizationRepository organizationRepository;
    @Autowired private UserAccountRepository userAccountRepository;
    @Autowired private DepartmentRepository departmentRepository;
    @Autowired private SupplierRepository supplierRepository;
    @Autowired private OrganizationMembershipRepository membershipRepository;
    @Autowired private RoleRepository roleRepository;
    @Autowired private PurchaseRequisitionRepository requisitionRepository;
    @Autowired private PurchaseOrderRepository purchaseOrderRepository;

    @Test
    void submitsApprovesAndCreatesThenIssuesPurchaseOrder() {
        Organization organization = organizationRepository.save(
                new Organization("Workflow Test Ltd", "PROC-WORKFLOW-TEST"));
        UserAccount requester = userAccountRepository.save(
                new UserAccount("workflow-requester@example.test", "test-hash"));
        UserAccount approver = userAccountRepository.save(
                new UserAccount("workflow-approver@example.test", "test-hash"));
        Department department = departmentRepository.save(
                new Department(organization, "Operations", "OPS-WORKFLOW", null));
        Supplier supplier = supplierRepository.save(
                new Supplier(organization, "SUP-WORKFLOW", "Office Supplies Ltd",
                        null, null, null, null));
        var adminRole = roleRepository.findByCode("ORG_ADMIN").orElseThrow();

        OrganizationMembership requesterMembership = new OrganizationMembership(organization, requester);
        requesterMembership.assignRole(adminRole);
        membershipRepository.save(requesterMembership);
        OrganizationMembership approverMembership = new OrganizationMembership(organization, approver);
        approverMembership.assignRole(adminRole);
        membershipRepository.save(approverMembership);

        PurchaseRequisition requisition = workflowService.createDraft(
                organization.getId(), requester.getId(), department.getId(),
                "REQ-WORKFLOW-0001", "Replacement office supplies");
        workflowService.addLine(organization.getId(), requisition.getId(), requester.getId(),
                null, "A4 paper", new BigDecimal("5.000"), new BigDecimal("15000.0000"));

        assertThatThrownBy(() -> workflowService.decide(
                organization.getId(), requisition.getId(), requester.getId(),
                ApprovalDecisionType.APPROVED, "Self approval"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("cannot approve");

        workflowService.submit(organization.getId(), requisition.getId(), requester.getId());
        ApprovalDecision decision = workflowService.decide(
                organization.getId(), requisition.getId(), approver.getId(),
                ApprovalDecisionType.APPROVED, "Approved by department administrator");

        assertThat(decision.getDecision()).isEqualTo(ApprovalDecisionType.APPROVED);
        assertThat(requisitionRepository.findByOrganizationIdAndId(
                organization.getId(), requisition.getId()).orElseThrow().getStatus())
                .isEqualTo(RequisitionStatus.APPROVED);

        RequisitionLine line = requisition.getLines().getFirst();
        PurchaseOrder order = workflowService.createPurchaseOrder(
                organization.getId(), requisition.getId(), approver.getId(), supplier.getId(),
                "PO-WORKFLOW-0001", "UGX", LocalDate.now(), "Main store", "Deliver during working hours",
                List.of(new PurchaseOrderLinePrice(line.getId(), new BigDecimal("14500.0000"))));

        assertThat(order.getStatus()).isEqualTo(PurchaseOrderStatus.DRAFT);
        assertThat(order.getLines()).hasSize(1);
        assertThat(order.getLines().getFirst().getUnitPrice()).isEqualByComparingTo("14500.0000");

        PurchaseOrder issued = workflowService.issuePurchaseOrder(
                organization.getId(), order.getId(), approver.getId());
        assertThat(issued.getStatus()).isEqualTo(PurchaseOrderStatus.ISSUED);
        assertThatThrownBy(() -> workflowService.issuePurchaseOrder(
                organization.getId(), order.getId(), approver.getId()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Only draft");
    }

    @Test
    void purchaseOrderRequiresApprovedRequisitionAndOrganizationScopedSupplier() {
        Organization organization = organizationRepository.save(
                new Organization("PO Guard Test Ltd", "PROC-PO-GUARD"));
        Organization otherOrganization = organizationRepository.save(
                new Organization("Other PO Test Ltd", "PROC-OTHER-PO"));
        UserAccount user = userAccountRepository.save(
                new UserAccount("po-guard@example.test", "test-hash"));
        Department department = departmentRepository.save(
                new Department(organization, "Operations", "OPS-PO-GUARD", null));
        Supplier foreignSupplier = supplierRepository.save(
                new Supplier(otherOrganization, "SUP-FOREIGN", "Foreign Supplier",
                        null, null, null, null));
        var adminRole = roleRepository.findByCode("ORG_ADMIN").orElseThrow();
        OrganizationMembership membership = new OrganizationMembership(organization, user);
        membership.assignRole(adminRole);
        membershipRepository.save(membership);

        PurchaseRequisition draft = workflowService.createDraft(
                organization.getId(), user.getId(), department.getId(),
                "REQ-PO-GUARD-0001", "Test approval guard");

        assertThatThrownBy(() -> workflowService.createPurchaseOrder(
                organization.getId(), draft.getId(), user.getId(), foreignSupplier.getId(),
                "PO-PO-GUARD-0001", "UGX", LocalDate.now(), null, null, List.of()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("approved requisitions");
    }

    @Test
    void rejectsActionsFromUsersWithoutAnActiveOrganizationMembership() {
        Organization organization = organizationRepository.save(
                new Organization("Unauthorized Test Ltd", "PROC-UNAUTH-TEST"));
        UserAccount user = userAccountRepository.save(
                new UserAccount("unauthorized@example.test", "test-hash"));
        Department department = departmentRepository.save(
                new Department(organization, "Operations", "OPS-UNAUTH", null));

        assertThatThrownBy(() -> workflowService.createDraft(
                organization.getId(), user.getId(), department.getId(),
                "REQ-UNAUTH-0001", "Should not be created"))
                .isInstanceOf(SecurityException.class)
                .hasMessageContaining("active user account");
    }
}
