package com.cloudprocure.procurement.controller;

import com.cloudprocure.procurement.dto.PurchaseRequestResponse;
import com.cloudprocure.procurement.service.PurchaseRequestService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/internal/procurement/requests")
public class InternalProcurementController {
    private final PurchaseRequestService purchaseRequestService;

    public InternalProcurementController(PurchaseRequestService purchaseRequestService) {
        this.purchaseRequestService = purchaseRequestService;
    }

    @GetMapping("/{id}/approved")
    public PurchaseRequestResponse approved(@PathVariable UUID id) {
        return purchaseRequestService.getApproved(id);
    }

    @PutMapping("/{id}/ordered")
    public PurchaseRequestResponse markOrdered(@PathVariable UUID id) {
        return purchaseRequestService.markOrdered(id);
    }

    @PutMapping("/{id}/completed")
    public PurchaseRequestResponse markCompleted(@PathVariable UUID id) {
        return purchaseRequestService.markCompleted(id);
    }
}
