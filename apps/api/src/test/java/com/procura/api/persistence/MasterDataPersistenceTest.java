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

import com.procura.api.masterdata.*;
import com.procura.api.organization.Organization;
import com.procura.api.organization.OrganizationRepository;

@SpringBootTest
@Transactional
class MasterDataPersistenceTest {
    @Autowired private OrganizationRepository organizationRepository;
    @Autowired private JdbcTemplate jdbcTemplate;
    @Autowired private DepartmentRepository departmentRepository;
    @Autowired private WarehouseRepository warehouseRepository;
    @Autowired private UnitOfMeasureRepository unitRepository;
    @Autowired private ItemRepository itemRepository;
    @Autowired private SupplierRepository supplierRepository;

    @Test
    void persistsOrganizationScopedMasterData() {
        Organization organization = organizationRepository.save(
                new Organization("Master Data Demo", "MASTER-DATA-DEMO"));

        Department department = departmentRepository.save(
                new Department(organization, "Information Technology", "IT", "Technology team"));
        Warehouse warehouse = warehouseRepository.save(
                new Warehouse(organization, "Main Store", "MAIN", "Kampala"));
        UnitOfMeasure unit = unitRepository.save(new UnitOfMeasure(organization, "Piece", "pcs"));
        Item item = itemRepository.save(new Item(
                organization, "LAP-001", "Laptop", "Business laptop", unit));
        Supplier supplier = supplierRepository.save(new Supplier(
                organization, "SUP-001", "Example Supplies Ltd", "Jane Doe",
                "sales@example.test", "+256700000000", "Kampala, Uganda"));

        assertThat(departmentRepository.findByOrganizationIdAndId(
                organization.getId(), department.getId())).isPresent();
        assertThat(warehouseRepository.findByOrganizationIdAndId(
                organization.getId(), warehouse.getId())).isPresent();
        assertThat(itemRepository.findByOrganizationIdAndId(
                organization.getId(), item.getId())).isPresent();
        assertThat(supplierRepository.findByOrganizationIdAndId(
                organization.getId(), supplier.getId())).isPresent();
        assertThat(itemRepository.findByOrganizationIdAndId(
                organization.getId(), item.getId()).orElseThrow()
                .getUnitOfMeasure().getSymbol()).isEqualTo("pcs");
    }

    @Test
    void sameDepartmentCodeCanExistInDifferentOrganizations() {
        Organization first = organizationRepository.save(new Organization("First Org", "FIRST-ORG"));
        Organization second = organizationRepository.save(new Organization("Second Org", "SECOND-ORG"));

        departmentRepository.save(new Department(first, "Operations", "OPS", null));
        departmentRepository.save(new Department(second, "Operations", "OPS", null));

        assertThat(departmentRepository.findAllByOrganizationIdOrderByName(first.getId())).hasSize(1);
        assertThat(departmentRepository.findAllByOrganizationIdOrderByName(second.getId())).hasSize(1);
    }

    @Test
    void organizationScopedRepositoriesDoNotReturnAnotherOrganizationsRecords() {
        Organization first = organizationRepository.save(new Organization("Tenant One", "TENANT-ONE"));
        Organization second = organizationRepository.save(new Organization("Tenant Two", "TENANT-TWO"));
        Department department = departmentRepository.save(
                new Department(first, "Finance", "FIN", null));

        assertThat(departmentRepository.findByOrganizationIdAndId(
                second.getId(), department.getId())).isEmpty();
    }

    @Test
    void itemCannotReferenceAUnitOwnedByAnotherOrganization() {
        Organization first = organizationRepository.saveAndFlush(
                new Organization("Item Owner", "ITEM-OWNER"));
        Organization second = organizationRepository.saveAndFlush(
                new Organization("Unit Owner", "UNIT-OWNER"));
        UnitOfMeasure foreignUnit = unitRepository.saveAndFlush(
                new UnitOfMeasure(second, "Kilogram", "kg"));

        assertThatThrownBy(() -> jdbcTemplate.update(
                """
                INSERT INTO items (id, organization_id, sku, name, unit_of_measure_id)
                VALUES (?, ?, ?, ?, ?)
                """,
                UUID.randomUUID(), first.getId(), "CROSS-001", "Invalid cross-tenant item",
                foreignUnit.getId()))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
\n}
