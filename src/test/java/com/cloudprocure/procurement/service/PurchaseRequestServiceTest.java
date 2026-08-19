package com.cloudprocure.procurement.service;

import com.cloudprocure.procurement.activity.ActivityEvent;
import com.cloudprocure.procurement.activity.ActivityPublisher;
import com.cloudprocure.procurement.domain.Actor;
import com.cloudprocure.procurement.domain.Department;
import com.cloudprocure.procurement.domain.PurchaseRequest;
import com.cloudprocure.procurement.domain.PurchaseRequestStatus;
import com.cloudprocure.procurement.dto.CreatePurchaseRequestRequest;
import com.cloudprocure.procurement.dto.PurchaseRequestItemRequest;
import com.cloudprocure.procurement.dto.PurchaseRequestResponse;
import com.cloudprocure.procurement.exception.BusinessRuleException;
import com.cloudprocure.procurement.repository.DepartmentRepository;
import com.cloudprocure.procurement.repository.PurchaseRequestRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PurchaseRequestServiceTest {

    private static final Instant NOW = Instant.parse("2026-08-17T12:00:00Z");
    private static final Actor REQUESTER =
            new Actor("Nimal Requester", "nimal.requester@example.com", "REQUESTER");

    @Mock private PurchaseRequestRepository requestRepository;
    @Mock private DepartmentRepository departmentRepository;
    @Mock private RequestNumberGenerator requestNumberGenerator;
    @Mock private ActorProvider actorProvider;
    @Mock private ActivityPublisher activityPublisher;

    private PurchaseRequestService service;

    @BeforeEach
    void setUp() {
        service = new PurchaseRequestService(requestRepository, departmentRepository, requestNumberGenerator,
                actorProvider, activityPublisher, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    void createRejectsInactiveDepartment() {
        UUID departmentId = UUID.randomUUID();
        when(departmentRepository.findById(departmentId))
                .thenReturn(Optional.of(Department.create(departmentId, "OLD", "Old Department", null, false, NOW)));

        assertThatThrownBy(() -> service.create(createRequest(departmentId)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("active");

        verify(requestRepository, never()).save(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void createUsesCurrentActorAndPublishesCreatedActivity() {
        UUID departmentId = UUID.randomUUID();
        when(departmentRepository.findById(departmentId))
                .thenReturn(Optional.of(Department.create(departmentId, "IT", "Information Technology", null, true, NOW)));
        when(requestNumberGenerator.next()).thenReturn("PR-2026-000001");
        when(actorProvider.currentActor()).thenReturn(REQUESTER);
        when(requestRepository.save(org.mockito.ArgumentMatchers.any())).thenAnswer(invocation -> invocation.getArgument(0));

        PurchaseRequestResponse response = service.create(createRequest(departmentId));

        assertThat(response.requestNumber()).isEqualTo("PR-2026-000001");
        assertThat(response.requesterEmail()).isEqualTo("nimal.requester@example.com");
        assertThat(response.status()).isEqualTo(PurchaseRequestStatus.DRAFT);

        ArgumentCaptor<ActivityEvent> event = ArgumentCaptor.forClass(ActivityEvent.class);
        verify(activityPublisher).publish(event.capture());
        assertThat(event.getValue().eventType()).isEqualTo("PURCHASE_REQUEST_CREATED");
        assertThat(event.getValue().actor()).isEqualTo("nimal.requester@example.com");
    }

    @Test
    void deleteRejectsSubmittedRequest() {
        PurchaseRequest request = requestWithItem();
        request.submit(NOW);
        when(requestRepository.findDetailedById(request.getId())).thenReturn(Optional.of(request));

        assertThatThrownBy(() -> service.delete(request.getId()))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("draft");

        verify(requestRepository, never()).delete(org.mockito.ArgumentMatchers.any(PurchaseRequest.class));
    }

    @Test
    void addItemThenSubmitUsesAggregateRulesAndPublishesActivities() {
        PurchaseRequest request = draftRequest();
        when(requestRepository.findDetailedById(request.getId())).thenReturn(Optional.of(request));
        when(actorProvider.currentActor()).thenReturn(REQUESTER);

        service.addItem(request.getId(), new PurchaseRequestItemRequest(
                "Laptop", "IT_EQUIPMENT", BigDecimal.valueOf(2), "EA",
                new BigDecimal("1200.00"), null, "Developer workstations"));
        PurchaseRequestResponse submitted = service.submit(request.getId());

        assertThat(submitted.status()).isEqualTo(PurchaseRequestStatus.SUBMITTED);
        assertThat(submitted.estimatedTotal()).isEqualByComparingTo("2400.00");
        assertThat(submitted.items()).hasSize(1);
        verify(activityPublisher, org.mockito.Mockito.times(2)).publish(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void approveSnapshotsCurrentActor() {
        PurchaseRequest request = requestWithItem();
        request.submit(NOW);
        Actor approver = new Actor("Amara Approver", "amara@example.com", "APPROVER");
        when(requestRepository.findDetailedById(request.getId())).thenReturn(Optional.of(request));
        when(actorProvider.currentActor()).thenReturn(approver);

        PurchaseRequestResponse response = service.approve(request.getId(), "Budget approved");

        assertThat(response.status()).isEqualTo(PurchaseRequestStatus.APPROVED);
        assertThat(response.approvalDecisions()).singleElement()
                .satisfies(decision -> assertThat(decision.approverEmail()).isEqualTo("amara@example.com"));
    }

    @Test
    void supplierSelectionAndRepeatedOrderedCallbackAreIdempotent() {
        PurchaseRequest request = requestWithItem();
        request.submit(NOW);
        request.approve(UUID.randomUUID(), REQUESTER, null, NOW);
        UUID supplierId = UUID.randomUUID();
        when(requestRepository.findDetailedById(request.getId())).thenReturn(Optional.of(request));
        when(actorProvider.currentActor()).thenReturn(REQUESTER);

        service.assignSupplier(request.getId(), supplierId);
        PurchaseRequestResponse first = service.markOrdered(request.getId());
        PurchaseRequestResponse second = service.markOrdered(request.getId());

        assertThat(first.status()).isEqualTo(PurchaseRequestStatus.ORDERED);
        assertThat(second.status()).isEqualTo(PurchaseRequestStatus.ORDERED);
        assertThat(second.selectedSupplierId()).isEqualTo(supplierId);
    }

    @Test
    void rejectRequiresReasonThroughAggregate() {
        PurchaseRequest request = requestWithItem();
        request.submit(NOW);
        when(requestRepository.findDetailedById(request.getId())).thenReturn(Optional.of(request));
        when(actorProvider.currentActor()).thenReturn(REQUESTER);

        assertThatThrownBy(() -> service.reject(request.getId(), " "))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("reason");
    }

    private CreatePurchaseRequestRequest createRequest(UUID departmentId) {
        return new CreatePurchaseRequestRequest(
                "20 Business Laptops", "Laptops for engineering", "Replace end-of-life devices",
                departmentId, "CC-IT-001", "LKR", LocalDate.of(2026, 9, 30));
    }

    private PurchaseRequest requestWithItem() {
        PurchaseRequest request = draftRequest();
        request.addItem(UUID.randomUUID(), "Laptop", "IT_EQUIPMENT",
                java.math.BigDecimal.ONE, "EA", new java.math.BigDecimal("1200.00"), null, null);
        return request;
    }

    private PurchaseRequest draftRequest() {
        return PurchaseRequest.create(
                UUID.randomUUID(), "PR-2026-000002", "Laptops", null, "Replacement",
                UUID.randomUUID(), "CC-IT", REQUESTER.name(), REQUESTER.email(), "LKR",
                LocalDate.of(2026, 9, 30), NOW);
    }
}
