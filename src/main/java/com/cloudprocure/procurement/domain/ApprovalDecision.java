package com.cloudprocure.procurement.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "approval_decisions")
public class ApprovalDecision {
    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "purchase_request_id", nullable = false)
    private PurchaseRequest purchaseRequest;

    @Column(name = "approver_name", nullable = false, length = 150)
    private String approverName;

    @Column(name = "approver_email", nullable = false, length = 254)
    private String approverEmail;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ApprovalDecisionType decision;

    @Column(length = 1000)
    private String reason;

    @Column(name = "decided_at", nullable = false)
    private Instant decidedAt;

    protected ApprovalDecision() {
    }

    static ApprovalDecision create(UUID id, PurchaseRequest request, Actor actor,
                                   ApprovalDecisionType decision, String reason, Instant decidedAt) {
        ApprovalDecision approval = new ApprovalDecision();
        approval.id = id;
        approval.purchaseRequest = request;
        approval.approverName = actor.name();
        approval.approverEmail = actor.email();
        approval.decision = decision;
        approval.reason = normalizeNullable(reason);
        approval.decidedAt = decidedAt;
        return approval;
    }

    private static String normalizeNullable(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    public UUID getId() {
        return id;
    }

    public String getApproverName() {
        return approverName;
    }

    public String getApproverEmail() {
        return approverEmail;
    }

    public ApprovalDecisionType getDecision() {
        return decision;
    }

    public String getReason() {
        return reason;
    }

    public Instant getDecidedAt() {
        return decidedAt;
    }
}
