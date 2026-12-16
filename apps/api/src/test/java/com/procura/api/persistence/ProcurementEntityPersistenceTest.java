package com.procura.api.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.procura.api.identity.UserAccount;
import com.procura.api.identity.UserAccountRepository;
import com.procura.api.masterdata.Department;
import com.procura.api.masterdata.DepartmentRepository;
import com.procura.api.masterdata.Item;
import com.procura.api.masterdata.ItemRepository;
import com.procura.api.masterdata.Supplier;
import com.procura.api.masterdata.SupplierRepository;
import com.procura.api.masterdata.UnitOfMeasure;
import com.procura.api.masterdata.UnitOfMeasureRepository;
import com.procura.api.organization.Organization;
import com.procura.api.organization.OrganizationRepository;
import com.procura.api.procurement.*;

@SpringBootTest
@Transactional
class ProcurementEntityPersistenceTest {
    @Autowired private OrganizationRepository organizationRepository;
    @Autowired private UserAccountRepository userAccountRepository;
    @Autowired private DepartmentRepository departmentRepository;
    @Autowired private UnitOfMeasureRepository unitOfMeasureRepository;
    @Autowired private ItemRepository itemRepository;
    @Autowired private SupplierRepository supplierRepository;
    @Autowired private PurchaseRequisitionRepository requisitionRepository;
    @Autowired private ApprovalDecisionRepository approvalDecisionRepository;
    @Autowired private PurchaseOrderRepository purchaseOrderRepository;

    @Test
    void persistsProcurementEntitiesAndLoadsTheirRelationships() {
        Organization organization = organizationRepository.save(
                new Organization("Procurement Entity Test", "PROC-ENTITY-TEST"));
        UserAccount requester = userAccountRepository.save(
                new UserAccount("procurement-entity@example.test", "test-only-hash"));
        Department department = departmentRepository.save(
                new Department(organization, "Operations", "OPS-ENTITY", null));
        UnitOfMeasure unit = unitOfMeasureRepository.save(
                new UnitOfMeasure(organization, "Piece", "pc"));
        Item item = itemRepository.save(
                new Item(organization, "ITEM-ENTITY-01", "Printer paper", null, unit));
        Supplier supplier = supplierRepository.save(new Supplier(
                organization, "SUP-ENTITY-01", "Office Supplies Ltd", null, null, null, null));

        PurchaseRequisition requisition = new PurchaseRequisition(
                organization, department, requester, "REQ-ENTITY-0001", "Office supplies needed");
        requisition.addLine(new RequisitionLine(
                organization, item, "Printer paper", new BigDecimal("10.000"), new BigDecimal("12.5000")));
        requisition = requisitionRepository.saveAndFlush(requisition);

        ApprovalDecision approval = approvalDecisionRepository.saveAndFlush(new ApprovalDecision(
                organization, requisition, requester, ApprovalDecisionType.APPROVED, "Approved for purchase"));

        PurchaseOrder order = new PurchaseOrder(
                organization, requisition, supplier, "PO-ENTITY-0001", "UGX",
                LocalDate.of(2026, 12, 17), "Kampala, Uganda", "Deliver to main store");
        order.addLine(new PurchaseOrderLine(
                organization, item, "Printer paper", new BigDecimal("10.000"), new BigDecimal("12.5000")));
        order = purchaseOrderRepository.saveAndFlush(order);

        PurchaseRequisition loadedRequisition = requisitionRepository
                .findByOrganizationIdAndId(organization.getId(), requisition.getId()).orElseThrow();
        PurchaseOrder loadedOrder = purchaseOrderRepository
                .findByOrganizationIdAndId(organization.getId(), order.getId()).orElseThrow();

        assertThat(loadedRequisition.getDepartment().getCode()).isEqualTo("OPS-ENTITY");
        assertThat(loadedRequisition.getRequester().getEmail()).isEqualTo("procurement-entity@example.test");
        assertThat(loadedRequisition.getLines()).hasSize(1);
        assertThat(loadedRequisition.getLines().get(0).getQuantity())
                .isEqualByComparingTo("10.000");
        assertThat(approvalDecisionRepository.findAllByOrganizationIdAndRequisitionIdOrderByDecidedAtAsc(
                organization.getId(), requisition.getId())).containsExactly(approval);
        assertThat(loadedOrder.getSupplier().getName()).isEqualTo("Office Supplies Ltd");
        assertThat(loadedOrder.getCurrencyCode()).isEqualTo("UGX");
        assertThat(loadedOrder.getLines()).hasSize(1);
        assertThat(loadedOrder.getLines().get(0).getUnitPrice()).isEqualByComparingTo("12.5000");
    }
}
