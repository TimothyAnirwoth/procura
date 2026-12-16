package com.procura.api.masterdata;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DepartmentRepository extends JpaRepository<Department, UUID> {
    List<Department> findAllByOrganizationIdOrderByName(UUID organizationId);
    Optional<Department> findByOrganizationIdAndId(UUID organizationId, UUID id);
    boolean existsByOrganizationIdAndCode(UUID organizationId, String code);
}
