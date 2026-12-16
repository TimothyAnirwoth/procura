package com.procura.api.masterdata;

import java.time.Instant;
import java.util.UUID;
import com.procura.api.organization.Organization;
import jakarta.persistence.*;

@Entity
@Table(name = "items", uniqueConstraints = @UniqueConstraint(
        name = "uq_items_organization_sku", columnNames = {"organization_id", "sku"}))
public class Item {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;
    @Column(nullable = false, length = 60)
    private String sku;
    @Column(nullable = false, length = 160)
    private String name;
    @Column(length = 1000)
    private String description;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "unit_of_measure_id", nullable = false)
    private UnitOfMeasure unitOfMeasure;
    @Column(nullable = false)
    private boolean active = true;
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Item() {}
    public Item(Organization organization, String sku, String name, String description, UnitOfMeasure unitOfMeasure) {
        this.organization = organization;
        this.sku = sku;
        this.name = name;
        this.description = description;
        this.unitOfMeasure = unitOfMeasure;
    }
    @PrePersist void onCreate() { Instant now = Instant.now(); createdAt = now; updatedAt = now; }
    @PreUpdate void onUpdate() { updatedAt = Instant.now(); }
    public UUID getId() { return id; }
    public Organization getOrganization() { return organization; }
    public String getSku() { return sku; }
    public String getName() { return name; }
    public UnitOfMeasure getUnitOfMeasure() { return unitOfMeasure; }
    public boolean isActive() { return active; }
}
