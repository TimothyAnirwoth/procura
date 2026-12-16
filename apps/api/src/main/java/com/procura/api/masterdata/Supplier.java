package com.procura.api.masterdata;

import java.time.Instant;
import java.util.UUID;
import com.procura.api.organization.Organization;
import jakarta.persistence.*;

@Entity
@Table(name = "suppliers", uniqueConstraints = @UniqueConstraint(
        name = "uq_suppliers_organization_code", columnNames = {"organization_id", "code"}))
public class Supplier {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;
    @Column(nullable = false, length = 40)
    private String code;
    @Column(nullable = false, length = 160)
    private String name;
    @Column(name = "contact_name", length = 120)
    private String contactName;
    @Column(length = 254)
    private String email;
    @Column(length = 40)
    private String phone;
    @Column(length = 500)
    private String address;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SupplierStatus status = SupplierStatus.ACTIVE;
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Supplier() {}
    public Supplier(Organization organization, String code, String name, String contactName,
            String email, String phone, String address) {
        this.organization = organization;
        this.code = code;
        this.name = name;
        this.contactName = contactName;
        this.email = email;
        this.phone = phone;
        this.address = address;
    }
    @PrePersist void onCreate() { Instant now = Instant.now(); createdAt = now; updatedAt = now; }
    @PreUpdate void onUpdate() { updatedAt = Instant.now(); }
    public UUID getId() { return id; }
    public Organization getOrganization() { return organization; }
    public String getCode() { return code; }
    public String getName() { return name; }
    public SupplierStatus getStatus() { return status; }
}
