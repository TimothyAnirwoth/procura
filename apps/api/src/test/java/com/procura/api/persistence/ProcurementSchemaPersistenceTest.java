package com.procura.api.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class ProcurementSchemaPersistenceTest {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void persistsRequisitionApprovalAndPurchaseOrderLifecycleRecords() {
        UUID organizationId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID departmentId = UUID.randomUUID();
        UUID supplierId = UUID.randomUUID();
        UUID itemId = UUID.randomUUID();
        UUID requisitionId = UUID.randomUUID();
        UUID requisitionLineId = UUID.randomUUID();
        UUID approvalId = UUID.randomUUID();
        UUID purchaseOrderId = UUID.randomUUID();
        UUID purchaseOrderLineId = UUID.randomUUID();

        jdbcTemplate.update(
                "INSERT INTO organizations (id, name, code) VALUES (?, ?, ?)",
                organizationId, "Procurement Test Org", "PROC-TEST");
        jdbcTemplate.update(
                "INSERT INTO user_accounts (id, email, password_hash) VALUES (?, ?, ?)",
                userId, "requester@example.test", "test-only-hash");
        jdbcTemplate.update(
                "INSERT INTO departments (id, organization_id, name, code) VALUES (?, ?, ?, ?)",
                departmentId, organizationId, "Operations", "OPS");
        jdbcTemplate.update(
                "INSERT INTO units_of_measure (id, organization_id, name, symbol) VALUES (?, ?, ?, ?)",
                UUID.randomUUID(), organizationId, "Piece", "pc");
        UUID unitId = jdbcTemplate.queryForObject(
                "SELECT id FROM units_of_measure WHERE organization_id = ?",
                UUID.class, organizationId);
        jdbcTemplate.update(
                "INSERT INTO items (id, organization_id, sku, name, unit_of_measure_id) VALUES (?, ?, ?, ?, ?)",
                itemId, organizationId, "ITEM-01", "Printer paper", unitId);
        jdbcTemplate.update(
                "INSERT INTO suppliers (id, organization_id, code, name) VALUES (?, ?, ?, ?)",
                supplierId, organizationId, "SUP-01", "Office Supplies Ltd");
        jdbcTemplate.update(
                """
                INSERT INTO purchase_requisitions
                    (id, organization_id, department_id, requester_user_id, requisition_number, justification, status)
                VALUES (?, ?, ?, ?, ?, ?, 'SUBMITTED')
                """,
                requisitionId, organizationId, departmentId, userId, "REQ-0001", "Office supplies required");
        jdbcTemplate.update(
                """
                INSERT INTO requisition_lines
                    (id, organization_id, requisition_id, item_id, description, quantity, estimated_unit_cost)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """,
                requisitionLineId, organizationId, requisitionId, itemId, "Printer paper", 10.000, 12.5000);
        jdbcTemplate.update(
                """
                INSERT INTO approval_decisions
                    (id, organization_id, requisition_id, approver_user_id, decision, comment)
                VALUES (?, ?, ?, ?, 'APPROVED', ?)
                """,
                approvalId, organizationId, requisitionId, userId, "Approved for procurement");
        jdbcTemplate.update(
                """
                INSERT INTO purchase_orders
                    (id, organization_id, requisition_id, supplier_id, purchase_order_number, currency_code, status)
                VALUES (?, ?, ?, ?, ?, 'UGX', 'DRAFT')
                """,
                purchaseOrderId, organizationId, requisitionId, supplierId, "PO-0001");
        jdbcTemplate.update(
                """
                INSERT INTO purchase_order_lines
                    (id, organization_id, purchase_order_id, item_id, description, quantity, unit_price)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """,
                purchaseOrderLineId, organizationId, purchaseOrderId, itemId, "Printer paper", 10.000, 12.5000);

        Integer requisitionCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM purchase_requisitions WHERE organization_id = ?",
                Integer.class, organizationId);
        Integer approvalCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM approval_decisions WHERE organization_id = ? AND requisition_id = ?",
                Integer.class, organizationId, requisitionId);
        Integer orderLineCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM purchase_order_lines WHERE organization_id = ? AND purchase_order_id = ?",
                Integer.class, organizationId, purchaseOrderId);

        assertThat(requisitionCount).isEqualTo(1);
        assertThat(approvalCount).isEqualTo(1);
        assertThat(orderLineCount).isEqualTo(1);
    }

    @Test
    void requisitionCannotReferenceAnotherOrganizationsDepartment() {
        UUID firstOrganization = UUID.randomUUID();
        UUID secondOrganization = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID foreignDepartmentId = UUID.randomUUID();

        jdbcTemplate.update(
                "INSERT INTO organizations (id, name, code) VALUES (?, ?, ?)",
                firstOrganization, "First procurement org", "PROC-FIRST");
        jdbcTemplate.update(
                "INSERT INTO organizations (id, name, code) VALUES (?, ?, ?)",
                secondOrganization, "Second procurement org", "PROC-SECOND");
        jdbcTemplate.update(
                "INSERT INTO user_accounts (id, email, password_hash) VALUES (?, ?, ?)",
                userId, "cross-tenant@example.test", "test-only-hash");
        jdbcTemplate.update(
                "INSERT INTO departments (id, organization_id, name, code) VALUES (?, ?, ?, ?)",
                foreignDepartmentId, secondOrganization, "Finance", "FIN");

        assertThatThrownBy(() -> jdbcTemplate.update(
                """
                INSERT INTO purchase_requisitions
                    (id, organization_id, department_id, requester_user_id, requisition_number, justification)
                VALUES (?, ?, ?, ?, ?, ?)
                """,
                UUID.randomUUID(), firstOrganization, foreignDepartmentId, userId,
                "REQ-CROSS", "Must fail tenant consistency"))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
