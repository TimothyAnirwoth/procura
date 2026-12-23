package com.procura.api.procurement;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.procura.api.identity.UserAccount;
import com.procura.api.masterdata.Department;
import com.procura.api.organization.Organization;
import jakarta.persistence.*;

@Entity
@Table(name = "purchase_requisitions")
public class PurchaseRequisition {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "department_id", nullable = false)
    private Department department;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "requester_user_id", nullable = false)
    private UserAccount requester;

    @Column(name = "requisition_number", nullable = false, length = 50)
    private String requisitionNumber;

    @Column(nullable = false, length = 2000)
    private String justification;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RequisitionStatus status = RequisitionStatus.DRAFT;

    @Column(name = "submitted_at")
    private Instant submittedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @OneToMany(mappedBy = "requisition", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RequisitionLine> lines = new ArrayList<>();

    @OneToMany(mappedBy = "requisition")
    @OrderBy("decidedAt ASC")
    private List<ApprovalDecision> approvalDecisions = new ArrayList<>();

    protected PurchaseRequisition() {
    }

    public PurchaseRequisition(Organization organization, Department department, UserAccount requester,
            String requisitionNumber, String justification) {
        this.organization = organization;
        this.department = department;
        this.requester = requester;
        this.requisitionNumber = requisitionNumber;
        this.justification = justification;
    }

    public void addLine(RequisitionLine line) {
        if (status != RequisitionStatus.DRAFT) {
            throw new IllegalStateException("Only draft requisitions can be changed.");
        }
        lines.add(line);
        line.setRequisition(this);
    }

    public void submit() {
        if (status != RequisitionStatus.DRAFT) {
            throw new IllegalStateException("Only draft requisitions can be submitted.");
        }
        if (lines.isEmpty()) {
            throw new IllegalStateException("A requisition must contain at least one line.");
        }
        status = RequisitionStatus.SUBMITTED;
        submittedAt = Instant.now();
    }

    public void recordDecision(ApprovalDecisionType decision) {
        if (status != RequisitionStatus.SUBMITTED) {
            throw new IllegalStateException("Only submitted requisitions can be decided.");
        }
        status = decision == ApprovalDecisionType.APPROVED
                ? RequisitionStatus.APPROVED : RequisitionStatus.REJECTED;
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
    public Department getDepartment() { return department; }
    public UserAccount getRequester() { return requester; }
    public String getRequisitionNumber() { return requisitionNumber; }
    public String getJustification() { return justification; }
    public RequisitionStatus getStatus() { return status; }
    public Instant getSubmittedAt() { return submittedAt; }
    public List<RequisitionLine> getLines() { return List.copyOf(lines); }
    public List<ApprovalDecision> getApprovalDecisions() { return List.copyOf(approvalDecisions); }
}
