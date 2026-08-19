package com.cloudprocure.procurement.domain;

import com.cloudprocure.procurement.exception.BusinessRuleException;
import com.cloudprocure.procurement.exception.InvalidTransitionException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PurchaseRequestTest {

    private static final Instant NOW = Instant.parse("2026-08-17T12:00:00Z");
    private static final Actor APPROVER = new Actor("Asha Manager", "asha.manager@example.com", "APPROVER");

    @Test
    void newRequestStartsAsDraftWithZeroTotal() {
        PurchaseRequest request = draftRequest();

        assertThat(request.getStatus()).isEqualTo(PurchaseRequestStatus.DRAFT);
        assertThat(request.getEstimatedTotal()).isEqualByComparingTo("0.00");
        assertThat(request.getVersion()).isZero();
    }

    @Test
    void addingItemsRecalculatesEstimatedTotal() {
        PurchaseRequest request = draftRequest();

        request.addItem(UUID.randomUUID(), "Business laptop", "IT_EQUIPMENT",
                new BigDecimal("2"), "EA", new BigDecimal("1250.50"), null, null);
        request.addItem(UUID.randomUUID(), "Docking station", "IT_EQUIPMENT",
                new BigDecimal("2"), "EA", new BigDecimal("149.99"), null, null);

        assertThat(request.getEstimatedTotal()).isEqualByComparingTo("2800.98");
        assertThat(request.getItems()).hasSize(2);
    }

    @Test
    void draftWithoutItemsCannotBeSubmitted() {
        PurchaseRequest request = draftRequest();

        assertThatThrownBy(() -> request.submit(NOW))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("item");
    }

    @Test
    void submittedRequestCannotBeEdited() {
        PurchaseRequest request = draftWithItem();
        request.submit(NOW);

        assertThatThrownBy(() -> request.updateDetails(
                "Changed title", "Changed", "Changed", "CC-200", LocalDate.now().plusDays(10), NOW))
                .isInstanceOf(InvalidTransitionException.class);
    }

    @Test
    void submittedRequestCanBeApprovedAndRecordsDecision() {
        PurchaseRequest request = draftWithItem();
        request.submit(NOW);

        request.approve(UUID.randomUUID(), APPROVER, "Budget confirmed", NOW.plusSeconds(60));

        assertThat(request.getStatus()).isEqualTo(PurchaseRequestStatus.APPROVED);
        assertThat(request.getApprovalDecisions()).singleElement().satisfies(decision -> {
            assertThat(decision.getDecision()).isEqualTo(ApprovalDecisionType.APPROVED);
            assertThat(decision.getApproverEmail()).isEqualTo("asha.manager@example.com");
        });
    }

    @Test
    void rejectionRequiresReason() {
        PurchaseRequest request = draftWithItem();
        request.submit(NOW);

        assertThatThrownBy(() -> request.reject(UUID.randomUUID(), APPROVER, " ", NOW.plusSeconds(60)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("reason");
    }

    @Test
    void supplierCanOnlyBeAssignedToApprovedRequest() {
        PurchaseRequest request = draftWithItem();

        assertThatThrownBy(() -> request.assignSupplier(UUID.randomUUID(), NOW))
                .isInstanceOf(InvalidTransitionException.class);
    }

    @Test
    void internalOrderTransitionsAreIdempotent() {
        PurchaseRequest request = approvedRequest();
        UUID supplierId = UUID.randomUUID();
        request.assignSupplier(supplierId, NOW);

        request.markOrdered(NOW.plusSeconds(120));
        request.markOrdered(NOW.plusSeconds(180));
        request.markCompleted(NOW.plusSeconds(240));
        request.markCompleted(NOW.plusSeconds(300));
        request.markOrdered(NOW.plusSeconds(360));

        assertThat(request.getStatus()).isEqualTo(PurchaseRequestStatus.COMPLETED);
        assertThat(request.getSelectedSupplierId()).isEqualTo(supplierId);
    }

    private PurchaseRequest approvedRequest() {
        PurchaseRequest request = draftWithItem();
        request.submit(NOW);
        request.approve(UUID.randomUUID(), APPROVER, "Approved", NOW.plusSeconds(60));
        return request;
    }

    private PurchaseRequest draftWithItem() {
        PurchaseRequest request = draftRequest();
        request.addItem(UUID.randomUUID(), "Business laptop", "IT_EQUIPMENT",
                new BigDecimal("20"), "EA", new BigDecimal("1200.00"), null, "16GB RAM");
        return request;
    }

    private PurchaseRequest draftRequest() {
        return PurchaseRequest.create(
                UUID.randomUUID(), "PR-2026-000001", "20 Business Laptops",
                "Laptops for engineering", "Replace end-of-life devices", UUID.randomUUID(),
                "CC-IT-001", "Nimal Requester", "nimal.requester@example.com", "LKR",
                LocalDate.of(2026, 9, 30), NOW);
    }
}
