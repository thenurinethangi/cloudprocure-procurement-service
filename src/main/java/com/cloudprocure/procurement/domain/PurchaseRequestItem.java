package com.cloudprocure.procurement.domain;

import com.cloudprocure.procurement.exception.BusinessRuleException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

@Entity
@Table(name = "purchase_request_items")
public class PurchaseRequestItem {
    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "purchase_request_id", nullable = false)
    private PurchaseRequest purchaseRequest;

    @Column(nullable = false, length = 500)
    private String description;

    @Column(nullable = false, length = 100)
    private String category;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal quantity;

    @Column(nullable = false, length = 30)
    private String unit;

    @Column(name = "estimated_unit_price", nullable = false, precision = 19, scale = 2)
    private BigDecimal estimatedUnitPrice;

    @Column(name = "estimated_total", nullable = false, precision = 19, scale = 2)
    private BigDecimal estimatedTotal;

    @Column(name = "preferred_supplier_id")
    private UUID preferredSupplierId;

    @Column(length = 1000)
    private String notes;

    protected PurchaseRequestItem() {
    }

    static PurchaseRequestItem create(UUID id, PurchaseRequest request, String description, String category,
                                      BigDecimal quantity, String unit, BigDecimal unitPrice,
                                      UUID preferredSupplierId, String notes) {
        PurchaseRequestItem item = new PurchaseRequestItem();
        item.id = id;
        item.purchaseRequest = request;
        item.update(description, category, quantity, unit, unitPrice, preferredSupplierId, notes);
        return item;
    }

    void update(String description, String category, BigDecimal quantity, String unit,
                BigDecimal unitPrice, UUID preferredSupplierId, String notes) {
        this.description = required(description, "Item description");
        this.category = required(category, "Item category");
        if (quantity == null || quantity.signum() <= 0) {
            throw new BusinessRuleException("Item quantity must be greater than zero");
        }
        if (unitPrice == null || unitPrice.signum() < 0) {
            throw new BusinessRuleException("Estimated unit price cannot be negative");
        }
        this.quantity = quantity.stripTrailingZeros();
        this.unit = required(unit, "Item unit");
        this.estimatedUnitPrice = unitPrice.setScale(2, RoundingMode.HALF_UP);
        this.estimatedTotal = quantity.multiply(unitPrice).setScale(2, RoundingMode.HALF_UP);
        this.preferredSupplierId = preferredSupplierId;
        this.notes = notes == null || notes.isBlank() ? null : notes.trim();
    }

    private static String required(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new BusinessRuleException(field + " is required");
        }
        return value.trim();
    }

    public UUID getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }

    public String getCategory() {
        return category;
    }

    public BigDecimal getQuantity() {
        return quantity;
    }

    public String getUnit() {
        return unit;
    }

    public BigDecimal getEstimatedUnitPrice() {
        return estimatedUnitPrice;
    }

    public BigDecimal getEstimatedTotal() {
        return estimatedTotal;
    }

    public UUID getPreferredSupplierId() {
        return preferredSupplierId;
    }

    public String getNotes() {
        return notes;
    }
}
