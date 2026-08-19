package com.cloudprocure.procurement.service;

import com.cloudprocure.procurement.activity.ActivityEvent;
import com.cloudprocure.procurement.activity.ActivityPublisher;
import com.cloudprocure.procurement.domain.Actor;
import com.cloudprocure.procurement.domain.Department;
import com.cloudprocure.procurement.domain.PurchaseRequest;
import com.cloudprocure.procurement.domain.PurchaseRequestStatus;
import com.cloudprocure.procurement.dto.CreatePurchaseRequestRequest;
import com.cloudprocure.procurement.dto.PurchaseRequestItemRequest;
import com.cloudprocure.procurement.dto.PageResponse;
import com.cloudprocure.procurement.dto.PurchaseRequestMapper;
import com.cloudprocure.procurement.dto.PurchaseRequestResponse;
import com.cloudprocure.procurement.dto.UpdatePurchaseRequestRequest;
import com.cloudprocure.procurement.exception.BusinessRuleException;
import com.cloudprocure.procurement.exception.ResourceNotFoundException;
import com.cloudprocure.procurement.repository.DepartmentRepository;
import com.cloudprocure.procurement.repository.PurchaseRequestRepository;
import com.cloudprocure.procurement.repository.PurchaseRequestSpecifications;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Service
public class PurchaseRequestService {
    private final PurchaseRequestRepository requestRepository;
    private final DepartmentRepository departmentRepository;
    private final RequestNumberGenerator requestNumberGenerator;
    private final ActorProvider actorProvider;
    private final ActivityPublisher activityPublisher;
    private final Clock clock;

    public PurchaseRequestService(PurchaseRequestRepository requestRepository,
                                  DepartmentRepository departmentRepository,
                                  RequestNumberGenerator requestNumberGenerator,
                                  ActorProvider actorProvider,
                                  ActivityPublisher activityPublisher,
                                  Clock clock) {
        this.requestRepository = requestRepository;
        this.departmentRepository = departmentRepository;
        this.requestNumberGenerator = requestNumberGenerator;
        this.actorProvider = actorProvider;
        this.activityPublisher = activityPublisher;
        this.clock = clock;
    }

    @Transactional
    public PurchaseRequestResponse create(CreatePurchaseRequestRequest request) {
        Department department = departmentRepository.findById(request.departmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department not found"));
        if (!department.isActive()) {
            throw new BusinessRuleException("Purchase requests require an active department");
        }
        Actor actor = actorProvider.currentActor();
        Instant now = clock.instant();
        PurchaseRequest purchaseRequest = PurchaseRequest.create(
                UUID.randomUUID(), requestNumberGenerator.next(), request.title(), request.description(),
                request.businessJustification(), request.departmentId(), request.costCenterCode(), actor.name(),
                actor.email(), request.currency(), request.neededByDate(), now);
        PurchaseRequest saved = requestRepository.save(purchaseRequest);
        publish(saved, actor, "PURCHASE_REQUEST_CREATED", "Purchase request " + saved.getRequestNumber() + " created");
        return PurchaseRequestMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public PurchaseRequestResponse get(UUID id) {
        return PurchaseRequestMapper.toResponse(findDetailed(id));
    }

    @Transactional(readOnly = true)
    public PageResponse<PurchaseRequestResponse> list(PurchaseRequestStatus status, UUID departmentId,
                                                      String search, Instant createdFrom, Instant createdTo,
                                                      Pageable pageable) {
        Specification<PurchaseRequest> specification = Specification
                .<PurchaseRequest>unrestricted()
                .and(PurchaseRequestSpecifications.status(status))
                .and(PurchaseRequestSpecifications.department(departmentId))
                .and(PurchaseRequestSpecifications.search(search))
                .and(PurchaseRequestSpecifications.createdFrom(createdFrom))
                .and(PurchaseRequestSpecifications.createdTo(createdTo));
        return PageResponse.from(requestRepository.findAll(specification, pageable)
                .map(PurchaseRequestMapper::toResponse));
    }

    @Transactional(readOnly = true)
    public PurchaseRequestResponse getApproved(UUID id) {
        PurchaseRequest request = findDetailed(id);
        if (request.getStatus() != PurchaseRequestStatus.APPROVED) {
            throw new BusinessRuleException("Purchase request must be approved before order creation");
        }
        if (request.getSelectedSupplierId() == null) {
            throw new BusinessRuleException("An approved supplier must be selected before order creation");
        }
        return PurchaseRequestMapper.toResponse(request);
    }

    @Transactional
    public PurchaseRequestResponse update(UUID id, UpdatePurchaseRequestRequest update) {
        PurchaseRequest request = findDetailed(id);
        request.updateDetails(update.title(), update.description(), update.businessJustification(),
                update.costCenterCode(), update.neededByDate(), clock.instant());
        return changed(request, "PURCHASE_REQUEST_UPDATED", "Purchase request updated");
    }

    @Transactional
    public PurchaseRequestResponse addItem(UUID id, PurchaseRequestItemRequest item) {
        PurchaseRequest request = findDetailed(id);
        request.addItem(UUID.randomUUID(), item.description(), item.category(), item.quantity(), item.unit(),
                item.estimatedUnitPrice(), item.preferredSupplierId(), item.notes(), clock.instant());
        return changed(request, "PURCHASE_REQUEST_ITEM_ADDED", "Purchase request item added");
    }

    @Transactional
    public PurchaseRequestResponse updateItem(UUID id, UUID itemId, PurchaseRequestItemRequest item) {
        PurchaseRequest request = findDetailed(id);
        request.updateItem(itemId, item.description(), item.category(), item.quantity(), item.unit(),
                item.estimatedUnitPrice(), item.preferredSupplierId(), item.notes(), clock.instant());
        return changed(request, "PURCHASE_REQUEST_ITEM_UPDATED", "Purchase request item updated");
    }

    @Transactional
    public PurchaseRequestResponse removeItem(UUID id, UUID itemId) {
        PurchaseRequest request = findDetailed(id);
        request.removeItem(itemId, clock.instant());
        return changed(request, "PURCHASE_REQUEST_ITEM_REMOVED", "Purchase request item removed");
    }

    @Transactional
    public PurchaseRequestResponse submit(UUID id) {
        PurchaseRequest request = findDetailed(id);
        request.submit(clock.instant());
        return changed(request, "PURCHASE_REQUEST_SUBMITTED", "Purchase request submitted");
    }

    @Transactional
    public PurchaseRequestResponse approve(UUID id, String reason) {
        PurchaseRequest request = findDetailed(id);
        Actor actor = actorProvider.currentActor();
        request.approve(UUID.randomUUID(), actor, reason, clock.instant());
        publish(request, actor, "PURCHASE_REQUEST_APPROVED", "Purchase request approved");
        return PurchaseRequestMapper.toResponse(request);
    }

    @Transactional
    public PurchaseRequestResponse reject(UUID id, String reason) {
        PurchaseRequest request = findDetailed(id);
        Actor actor = actorProvider.currentActor();
        request.reject(UUID.randomUUID(), actor, reason, clock.instant());
        publish(request, actor, "PURCHASE_REQUEST_REJECTED", "Purchase request rejected");
        return PurchaseRequestMapper.toResponse(request);
    }

    @Transactional
    public PurchaseRequestResponse cancel(UUID id, String reason) {
        PurchaseRequest request = findDetailed(id);
        request.cancel(reason, clock.instant());
        return changed(request, "PURCHASE_REQUEST_CANCELLED", "Purchase request cancelled");
    }

    @Transactional
    public PurchaseRequestResponse assignSupplier(UUID id, UUID supplierId) {
        PurchaseRequest request = findDetailed(id);
        request.assignSupplier(supplierId, clock.instant());
        return changed(request, "PURCHASE_REQUEST_SUPPLIER_SELECTED", "Supplier selected");
    }

    @Transactional
    public PurchaseRequestResponse markOrdered(UUID id) {
        PurchaseRequest request = findDetailed(id);
        PurchaseRequestStatus before = request.getStatus();
        request.markOrdered(clock.instant());
        if (before != request.getStatus()) {
            publish(request, actorProvider.currentActor(), "PURCHASE_REQUEST_ORDERED", "Purchase order created");
        }
        return PurchaseRequestMapper.toResponse(request);
    }

    @Transactional
    public PurchaseRequestResponse markCompleted(UUID id) {
        PurchaseRequest request = findDetailed(id);
        PurchaseRequestStatus before = request.getStatus();
        request.markCompleted(clock.instant());
        if (before != request.getStatus()) {
            publish(request, actorProvider.currentActor(), "PURCHASE_REQUEST_COMPLETED", "Procurement completed");
        }
        return PurchaseRequestMapper.toResponse(request);
    }

    @Transactional
    public void delete(UUID id) {
        PurchaseRequest request = findDetailed(id);
        if (request.getStatus() != PurchaseRequestStatus.DRAFT) {
            throw new BusinessRuleException("Only a draft purchase request can be deleted");
        }
        requestRepository.delete(request);
        publish(request, actorProvider.currentActor(), "PURCHASE_REQUEST_DELETED", "Draft purchase request deleted");
    }

    private PurchaseRequestResponse changed(PurchaseRequest request, String eventType, String summary) {
        publish(request, actorProvider.currentActor(), eventType, summary);
        return PurchaseRequestMapper.toResponse(request);
    }

    private PurchaseRequest findDetailed(UUID id) {
        return requestRepository.findDetailedById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase request not found"));
    }

    private void publish(PurchaseRequest request, Actor actor, String eventType, String summary) {
        activityPublisher.publish(new ActivityEvent(UUID.randomUUID(), "procurement-service", eventType,
                "PURCHASE_REQUEST", request.getId().toString(), actor.email(), summary,
                Map.of("requestNumber", request.getRequestNumber(), "status", request.getStatus().name()),
                clock.instant()));
    }
}
