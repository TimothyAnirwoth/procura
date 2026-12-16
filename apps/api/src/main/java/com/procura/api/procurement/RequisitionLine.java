package com.procura.api.procurement;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import com.procura.api.masterdata.Item;
import com.procura.api.organization.Organization;
import jakarta.persistence.*;

@Entity
@Table(name = "requisition_lines")
public class RequisitionLine {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "requisition_id", nullable = false)
    private PurchaseRequisition requisition;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id")
    private Item item;

    @Column(nullable = false, length = 500)
    private String description;

    @Column(nullable = false, precision = 18, scale = 3)
    private BigDecimal quantity;

    @Column(name = "estimated_unit_cost", precision = 19, scale = 4)
    private BigDecimal estimatedUnitCost;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected RequisitionLine() {
    }

    public RequisitionLine(Organization organization, Item item, String description,
            BigDecimal quantity, BigDecimal estimatedUnitCost) {
        this.organization = organization;
        this.item = item;
        this.description = description;
        this.quantity = quantity;
        this.estimatedUnitCost = estimatedUnitCost;
    }

    void setRequisition(PurchaseRequisition requisition) {
        this.requisition = requisition;
    }

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
    }

    public UUID getId() { return id; }
    public Organization getOrganization() { return organization; }
    public PurchaseRequisition getRequisition() { return requisition; }
    public Item getItem() { return item; }
    public String getDescription() { return description; }
    public BigDecimal getQuantity() { return quantity; }
    public BigDecimal getEstimatedUnitCost() { return estimatedUnitCost; }
}
