package com.cloudprocure.procurement.domain;

import com.cloudprocure.procurement.exception.BusinessRuleException;
import com.cloudprocure.procurement.exception.InvalidTransitionException;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "purchase_requests")
public class PurchaseRequest {
    @Id
    private UUID id;

    @Column(name = "request_number", nullable = false, unique = true, length = 40)
    private String requestNumber;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(length = 2000)
    private String description;

    @Column(name = "business_justification", nullable = false, length = 2000)
    private String businessJustification;

    @Column(name = "department_id", nullable = false)
    private UUID departmentId;

    @Column(name = "cost_center_code", nullable = false, length = 50)
    private String costCenterCode;

    @Column(name = "requester_name", nullable = false, length = 150)
    private String requesterName;

    @Column(name = "requester_email", nullable = false, length = 254)
    private String requesterEmail;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(name = "estimated_total", nullable = false, precision = 19, scale = 2)
    private BigDecimal estimatedTotal;

    @Column(name = "needed_by_date", nullable = false)
    private LocalDate neededByDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PurchaseRequestStatus status;

    @Column(name = "selected_supplier_id")
    private UUID selectedSupplierId;

    @Column(name = "cancellation_reason", length = 1000)
    private String cancellationReason;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    private long version;

    @OneToMany(mappedBy = "purchaseRequest", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("description ASC")
    private final List<PurchaseRequestItem> items = new ArrayList<>();

    @OneToMany(mappedBy = "purchaseRequest", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("decidedAt ASC")
    private final List<ApprovalDecision> approvalDecisions = new ArrayList<>();

    protected PurchaseRequest() {
    }

    public static PurchaseRequest create(UUID id, String requestNumber, String title, String description,
                                         String businessJustification, UUID departmentId, String costCenterCode,
                                         String requesterName, String requesterEmail, String currency,
                                         LocalDate neededByDate, Instant now) {
        PurchaseRequest request = new PurchaseRequest();
        request.id = Objects.requireNonNull(id, "id");
        request.requestNumber = required(requestNumber, "Request number");
        request.title = required(title, "Title");
        request.description = nullable(description);
        request.businessJustification = required(businessJustification, "Business justification");
        request.departmentId = Objects.requireNonNull(departmentId, "departmentId");
        request.costCenterCode = required(costCenterCode, "Cost center code");
        request.requesterName = required(requesterName, "Requester name");
        request.requesterEmail = required(requesterEmail, "Requester email").toLowerCase();
        request.currency = required(currency, "Currency").toUpperCase();
        if (request.currency.length() != 3) {
            throw new BusinessRuleException("Currency must be a three-letter ISO code");
        }
        request.neededByDate = Objects.requireNonNull(neededByDate, "neededByDate");
        request.estimatedTotal = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        request.status = PurchaseRequestStatus.DRAFT;
        request.createdAt = Objects.requireNonNull(now, "now");
        request.updatedAt = now;
        return request;
    }

    public PurchaseRequestItem addItem(UUID itemId, String description, String category, BigDecimal quantity,
                                       String unit, BigDecimal unitPrice, UUID preferredSupplierId, String notes) {
        return addItem(itemId, description, category, quantity, unit, unitPrice, preferredSupplierId, notes,
                updatedAt);
    }

    public PurchaseRequestItem addItem(UUID itemId, String description, String category, BigDecimal quantity,
                                       String unit, BigDecimal unitPrice, UUID preferredSupplierId, String notes,
                                       Instant now) {
        requireDraft("add items");
        if (items.stream().anyMatch(item -> item.getId().equals(itemId))) {
            throw new BusinessRuleException("Item already exists");
        }
        PurchaseRequestItem item = PurchaseRequestItem.create(itemId, this, description, category, quantity,
                unit, unitPrice, preferredSupplierId, notes);
        items.add(item);
        recalculateTotal();
        updatedAt = Objects.requireNonNull(now, "now");
        return item;
    }

    public void updateItem(UUID itemId, String description, String category, BigDecimal quantity, String unit,
                           BigDecimal unitPrice, UUID preferredSupplierId, String notes, Instant now) {
        requireDraft("update items");
        item(itemId).update(description, category, quantity, unit, unitPrice, preferredSupplierId, notes);
        recalculateTotal();
        updatedAt = now;
    }

    public void removeItem(UUID itemId, Instant now) {
        requireDraft("remove items");
        if (!items.removeIf(item -> item.getId().equals(itemId))) {
            throw new BusinessRuleException("Purchase request item not found");
        }
        recalculateTotal();
        updatedAt = now;
    }

    public void updateDetails(String title, String description, String businessJustification,
                              String costCenterCode, LocalDate neededByDate, Instant now) {
        requireDraft("edit request details");
        this.title = required(title, "Title");
        this.description = nullable(description);
        this.businessJustification = required(businessJustification, "Business justification");
        this.costCenterCode = required(costCenterCode, "Cost center code");
        this.neededByDate = Objects.requireNonNull(neededByDate, "neededByDate");
        this.updatedAt = now;
    }

    public void submit(Instant now) {
        requireStatus(PurchaseRequestStatus.DRAFT, "submit");
        if (items.isEmpty()) {
            throw new BusinessRuleException("A purchase request needs at least one item before submission");
        }
        status = PurchaseRequestStatus.SUBMITTED;
        updatedAt = now;
    }

    public void approve(UUID decisionId, Actor actor, String reason, Instant now) {
        requireStatus(PurchaseRequestStatus.SUBMITTED, "approve");
        approvalDecisions.add(ApprovalDecision.create(decisionId, this, actor,
                ApprovalDecisionType.APPROVED, reason, now));
        status = PurchaseRequestStatus.APPROVED;
        updatedAt = now;
    }

    public void reject(UUID decisionId, Actor actor, String reason, Instant now) {
        requireStatus(PurchaseRequestStatus.SUBMITTED, "reject");
        if (reason == null || reason.isBlank()) {
            throw new BusinessRuleException("A rejection reason is required");
        }
        approvalDecisions.add(ApprovalDecision.create(decisionId, this, actor,
                ApprovalDecisionType.REJECTED, reason, now));
        status = PurchaseRequestStatus.REJECTED;
        updatedAt = now;
    }

    public void assignSupplier(UUID supplierId, Instant now) {
        requireStatus(PurchaseRequestStatus.APPROVED, "assign a supplier");
        selectedSupplierId = Objects.requireNonNull(supplierId, "supplierId");
        updatedAt = now;
    }

    public void cancel(String reason, Instant now) {
        if (status != PurchaseRequestStatus.DRAFT
                && status != PurchaseRequestStatus.SUBMITTED
                && status != PurchaseRequestStatus.APPROVED) {
            throw new InvalidTransitionException("Cannot cancel a purchase request in status " + status);
        }
        if (reason == null || reason.isBlank()) {
            throw new BusinessRuleException("A cancellation reason is required");
        }
        cancellationReason = reason.trim();
        status = PurchaseRequestStatus.CANCELLED;
        updatedAt = now;
    }

    public void markOrdered(Instant now) {
        if (status == PurchaseRequestStatus.ORDERED || status == PurchaseRequestStatus.COMPLETED) {
            return;
        }
        requireStatus(PurchaseRequestStatus.APPROVED, "mark as ordered");
        if (selectedSupplierId == null) {
            throw new BusinessRuleException("An approved supplier must be selected before ordering");
        }
        status = PurchaseRequestStatus.ORDERED;
        updatedAt = now;
    }

    public void markCompleted(Instant now) {
        if (status == PurchaseRequestStatus.COMPLETED) {
            return;
        }
        requireStatus(PurchaseRequestStatus.ORDERED, "mark as completed");
        status = PurchaseRequestStatus.COMPLETED;
        updatedAt = now;
    }

    private PurchaseRequestItem item(UUID itemId) {
        return items.stream().filter(candidate -> candidate.getId().equals(itemId)).findFirst()
                .orElseThrow(() -> new BusinessRuleException("Purchase request item not found"));
    }

    private void recalculateTotal() {
        estimatedTotal = items.stream()
                .map(PurchaseRequestItem::getEstimatedTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    private void requireDraft(String action) {
        requireStatus(PurchaseRequestStatus.DRAFT, action);
    }

    private void requireStatus(PurchaseRequestStatus requiredStatus, String action) {
        if (status != requiredStatus) {
            throw new InvalidTransitionException(
                    "Cannot " + action + " when purchase request status is " + status);
        }
    }

    private static String required(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new BusinessRuleException(field + " is required");
        }
        return value.trim();
    }

    private static String nullable(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    public UUID getId() { return id; }
    public String getRequestNumber() { return requestNumber; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getBusinessJustification() { return businessJustification; }
    public UUID getDepartmentId() { return departmentId; }
    public String getCostCenterCode() { return costCenterCode; }
    public String getRequesterName() { return requesterName; }
    public String getRequesterEmail() { return requesterEmail; }
    public String getCurrency() { return currency; }
    public BigDecimal getEstimatedTotal() { return estimatedTotal; }
    public LocalDate getNeededByDate() { return neededByDate; }
    public PurchaseRequestStatus getStatus() { return status; }
    public UUID getSelectedSupplierId() { return selectedSupplierId; }
    public String getCancellationReason() { return cancellationReason; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public long getVersion() { return version; }
    public List<PurchaseRequestItem> getItems() { return List.copyOf(items); }
    public List<ApprovalDecision> getApprovalDecisions() { return List.copyOf(approvalDecisions); }
}
