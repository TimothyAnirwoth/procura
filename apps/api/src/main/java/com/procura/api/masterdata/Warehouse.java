package com.procura.api.masterdata;

import java.time.Instant;
import java.util.UUID;

import com.procura.api.organization.Organization;
import jakarta.persistence.*;

@Entity
@Table(name = "warehouses", uniqueConstraints = @UniqueConstraint(
        name = "uq_warehouses_organization_code", columnNames = {"organization_id", "code"}))
public class Warehouse {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;
    @Column(nullable = false, length = 120)
    private String name;
    @Column(nullable = false, length = 40)
    private String code;
    @Column(length = 255)
    private String location;
    @Column(nullable = false)
    private boolean active = true;
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Warehouse() {}
    public Warehouse(Organization organization, String name, String code, String location) {
        this.organization = organization;
        this.name = name;
        this.code = code;
        this.location = location;
    }
    @PrePersist void onCreate() { Instant now = Instant.now(); createdAt = now; updatedAt = now; }
    @PreUpdate void onUpdate() { updatedAt = Instant.now(); }
    public UUID getId() { return id; }
    public Organization getOrganization() { return organization; }
    public String getName() { return name; }
    public String getCode() { return code; }
    public String getLocation() { return location; }
    public boolean isActive() { return active; }
}
