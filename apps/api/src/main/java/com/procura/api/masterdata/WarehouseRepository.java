package com.procura.api.masterdata;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WarehouseRepository extends JpaRepository<Warehouse, UUID> {
    List<Warehouse> findAllByOrganizationIdOrderByName(UUID organizationId);
    Optional<Warehouse> findByOrganizationIdAndId(UUID organizationId, UUID id);
    boolean existsByOrganizationIdAndCode(UUID organizationId, String code);
}
