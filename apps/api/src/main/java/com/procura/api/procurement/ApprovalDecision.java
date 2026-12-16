package com.procura.api.procurement;

import java.time.Instant;
import java.util.UUID;

import com.procura.api.identity.UserAccount;
import com.procura.api.organization.Organization;
import jakarta.persistence.*;

@Entity
@Table(name = "approval_decisions")
public class ApprovalDecision {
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
    @JoinColumn(name = "approver_user_id", nullable = false)
    private UserAccount approver;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ApprovalDecisionType decision;

    @Column(length = 1000)
    private String comment;

    @Column(name = "decided_at", nullable = false, updatable = false)
    private Instant decidedAt;

    protected ApprovalDecision() {
    }

    public ApprovalDecision(Organization organization, PurchaseRequisition requisition, UserAccount approver,
            ApprovalDecisionType decision, String comment) {
        this.organization = organization;
        this.requisition = requisition;
        this.approver = approver;
        this.decision = decision;
        this.comment = comment;
    }

    @PrePersist
    void onCreate() {
        decidedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public Organization getOrganization() { return organization; }
    public PurchaseRequisition getRequisition() { return requisition; }
    public UserAccount getApprover() { return approver; }
    public ApprovalDecisionType getDecision() { return decision; }
    public String getComment() { return comment; }
    public Instant getDecidedAt() { return decidedAt; }
}
