package com.procura.api.masterdata;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ItemRepository extends JpaRepository<Item, UUID> {
    List<Item> findAllByOrganizationIdOrderByName(UUID organizationId);
    Optional<Item> findByOrganizationIdAndId(UUID organizationId, UUID id);
    boolean existsByOrganizationIdAndSku(UUID organizationId, String sku);
}
