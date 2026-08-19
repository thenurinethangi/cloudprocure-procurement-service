package com.cloudprocure.procurement.controller;

import com.cloudprocure.procurement.dto.CreatePurchaseRequestRequest;
import com.cloudprocure.procurement.dto.DecisionRequest;
import com.cloudprocure.procurement.dto.PageResponse;
import com.cloudprocure.procurement.dto.PurchaseRequestItemRequest;
import com.cloudprocure.procurement.dto.PurchaseRequestResponse;
import com.cloudprocure.procurement.dto.RequiredReasonRequest;
import com.cloudprocure.procurement.dto.SupplierSelectionRequest;
import com.cloudprocure.procurement.dto.UpdatePurchaseRequestRequest;
import com.cloudprocure.procurement.domain.PurchaseRequestStatus;
import com.cloudprocure.procurement.service.PurchaseRequestService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.time.Instant;
import java.util.UUID;

@RestController
@RequestMapping("/api/procurement/requests")
public class PurchaseRequestController {
    private final PurchaseRequestService purchaseRequestService;

    public PurchaseRequestController(PurchaseRequestService purchaseRequestService) {
        this.purchaseRequestService = purchaseRequestService;
    }

    @PostMapping
    public ResponseEntity<PurchaseRequestResponse> create(
            @Valid @RequestBody CreatePurchaseRequestRequest request) {
        PurchaseRequestResponse created = purchaseRequestService.create(request);
        return ResponseEntity.created(URI.create("/api/procurement/requests/" + created.id())).body(created);
    }

    @GetMapping("/{id}")
    public PurchaseRequestResponse get(@PathVariable UUID id) {
        return purchaseRequestService.get(id);
    }

    @GetMapping
    public PageResponse<PurchaseRequestResponse> list(
            @RequestParam(required = false) PurchaseRequestStatus status,
            @RequestParam(required = false) UUID departmentId,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant createdFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant createdTo,
            @PageableDefault(size = 20, sort = "createdAt", direction = org.springframework.data.domain.Sort.Direction.DESC)
            Pageable pageable) {
        return purchaseRequestService.list(status, departmentId, search, createdFrom, createdTo, pageable);
    }

    @PutMapping("/{id}")
    public PurchaseRequestResponse update(@PathVariable UUID id,
                                          @Valid @RequestBody UpdatePurchaseRequestRequest request) {
        return purchaseRequestService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        purchaseRequestService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/items")
    public ResponseEntity<PurchaseRequestResponse> addItem(@PathVariable UUID id,
                                                           @Valid @RequestBody PurchaseRequestItemRequest request) {
        PurchaseRequestResponse updated = purchaseRequestService.addItem(id, request);
        return ResponseEntity.created(URI.create("/api/procurement/requests/" + id)).body(updated);
    }

    @PutMapping("/{id}/items/{itemId}")
    public PurchaseRequestResponse updateItem(@PathVariable UUID id, @PathVariable UUID itemId,
                                              @Valid @RequestBody PurchaseRequestItemRequest request) {
        return purchaseRequestService.updateItem(id, itemId, request);
    }

    @DeleteMapping("/{id}/items/{itemId}")
    public PurchaseRequestResponse removeItem(@PathVariable UUID id, @PathVariable UUID itemId) {
        return purchaseRequestService.removeItem(id, itemId);
    }

    @PostMapping("/{id}/submit")
    public PurchaseRequestResponse submit(@PathVariable UUID id) {
        return purchaseRequestService.submit(id);
    }

    @PostMapping("/{id}/approve")
    public PurchaseRequestResponse approve(@PathVariable UUID id,
                                           @Valid @RequestBody(required = false) DecisionRequest request) {
        return purchaseRequestService.approve(id, request == null ? null : request.reason());
    }

    @PostMapping("/{id}/reject")
    public PurchaseRequestResponse reject(@PathVariable UUID id,
                                          @Valid @RequestBody RequiredReasonRequest request) {
        return purchaseRequestService.reject(id, request.reason());
    }

    @PostMapping("/{id}/cancel")
    public PurchaseRequestResponse cancel(@PathVariable UUID id,
                                          @Valid @RequestBody RequiredReasonRequest request) {
        return purchaseRequestService.cancel(id, request.reason());
    }

    @PostMapping("/{id}/supplier")
    public PurchaseRequestResponse assignSupplier(@PathVariable UUID id,
                                                  @Valid @RequestBody SupplierSelectionRequest request) {
        return purchaseRequestService.assignSupplier(id, request.supplierId());
    }
}
