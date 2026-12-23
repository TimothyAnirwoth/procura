package com.procura.api.procurement;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.procura.api.masterdata.Supplier;
import com.procura.api.organization.Organization;
import jakarta.persistence.*;

@Entity
@Table(name = "purchase_orders")
public class PurchaseOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "requisition_id", nullable = false)
    private PurchaseRequisition requisition;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "supplier_id", nullable = false)
    private Supplier supplier;

    @Column(name = "purchase_order_number", nullable = false, length = 50)
    private String purchaseOrderNumber;

    @Column(name = "currency_code", nullable = false, length = 3)
    private String currencyCode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PurchaseOrderStatus status = PurchaseOrderStatus.DRAFT;

    @Column(name = "order_date")
    private LocalDate orderDate;

    @Column(name = "delivery_address", length = 500)
    private String deliveryAddress;

    @Column(length = 2000)
    private String notes;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @OneToMany(mappedBy = "purchaseOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PurchaseOrderLine> lines = new ArrayList<>();

    protected PurchaseOrder() {
    }

    public PurchaseOrder(Organization organization, PurchaseRequisition requisition, Supplier supplier,
            String purchaseOrderNumber, String currencyCode, LocalDate orderDate,
            String deliveryAddress, String notes) {
        this.organization = organization;
        this.requisition = requisition;
        this.supplier = supplier;
        this.purchaseOrderNumber = purchaseOrderNumber;
        this.currencyCode = currencyCode;
        this.orderDate = orderDate;
        this.deliveryAddress = deliveryAddress;
        this.notes = notes;
    }

    public void addLine(PurchaseOrderLine line) {
        if (status != PurchaseOrderStatus.DRAFT) {
            throw new IllegalStateException("Only draft purchase orders can be changed.");
        }
        lines.add(line);
        line.setPurchaseOrder(this);
    }

    public void issue() {
        if (status != PurchaseOrderStatus.DRAFT) {
            throw new IllegalStateException("Only draft purchase orders can be issued.");
        }
        if (lines.isEmpty()) {
            throw new IllegalStateException("A purchase order must contain at least one line.");
        }
        status = PurchaseOrderStatus.ISSUED;
    }

    public void cancel() {
        if (status != PurchaseOrderStatus.DRAFT && status != PurchaseOrderStatus.ISSUED) {
            throw new IllegalStateException("Only draft or issued purchase orders can be cancelled.");
        }
        status = PurchaseOrderStatus.CANCELLED;
    }

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public Organization getOrganization() { return organization; }
    public PurchaseRequisition getRequisition() { return requisition; }
    public Supplier getSupplier() { return supplier; }
    public String getPurchaseOrderNumber() { return purchaseOrderNumber; }
    public String getCurrencyCode() { return currencyCode; }
    public PurchaseOrderStatus getStatus() { return status; }
    public LocalDate getOrderDate() { return orderDate; }
    public String getDeliveryAddress() { return deliveryAddress; }
    public String getNotes() { return notes; }
    public List<PurchaseOrderLine> getLines() { return List.copyOf(lines); }
}
