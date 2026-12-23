package com.procura.api.procurement;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.procura.api.access.RoleRepository;
import com.procura.api.identity.UserAccount;
import com.procura.api.identity.UserAccountRepository;
import com.procura.api.masterdata.Department;
import com.procura.api.masterdata.DepartmentRepository;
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
    @Autowired private OrganizationMembershipRepository membershipRepository;
    @Autowired private RoleRepository roleRepository;
    @Autowired private PurchaseRequisitionRepository requisitionRepository;

    @Test
    void submitsAndApprovesRequisitionButPreventsRequesterFromApprovingOwnRequest() {
        Organization organization = organizationRepository.save(
                new Organization("Workflow Test Ltd", "PROC-WORKFLOW-TEST"));
        UserAccount requester = userAccountRepository.save(
                new UserAccount("workflow-requester@example.test", "test-hash"));
        UserAccount approver = userAccountRepository.save(
                new UserAccount("workflow-approver@example.test", "test-hash"));
        Department department = departmentRepository.save(
                new Department(organization, "Operations", "OPS-WORKFLOW", null));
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
                .hasMessageContaining("active organization membership");
    }
}
