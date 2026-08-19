package com.cloudprocure.procurement.dto;

import com.cloudprocure.procurement.domain.ApprovalDecision;
import com.cloudprocure.procurement.domain.PurchaseRequest;
import com.cloudprocure.procurement.domain.PurchaseRequestItem;

public final class PurchaseRequestMapper {
    private PurchaseRequestMapper() {
    }

    public static PurchaseRequestResponse toResponse(PurchaseRequest request) {
        return new PurchaseRequestResponse(
                request.getId(), request.getRequestNumber(), request.getTitle(), request.getDescription(),
                request.getBusinessJustification(), request.getDepartmentId(), request.getCostCenterCode(),
                request.getRequesterName(), request.getRequesterEmail(), request.getCurrency(),
                request.getEstimatedTotal(), request.getNeededByDate(), request.getStatus(),
                request.getSelectedSupplierId(), request.getCancellationReason(), request.getCreatedAt(),
                request.getUpdatedAt(), request.getVersion(),
                request.getItems().stream().map(PurchaseRequestMapper::toItemResponse).toList(),
                request.getApprovalDecisions().stream().map(PurchaseRequestMapper::toDecisionResponse).toList());
    }

    private static PurchaseRequestItemResponse toItemResponse(PurchaseRequestItem item) {
        return new PurchaseRequestItemResponse(item.getId(), item.getDescription(), item.getCategory(),
                item.getQuantity(), item.getUnit(), item.getEstimatedUnitPrice(), item.getEstimatedTotal(),
                item.getPreferredSupplierId(), item.getNotes());
    }

    private static ApprovalDecisionResponse toDecisionResponse(ApprovalDecision decision) {
        return new ApprovalDecisionResponse(decision.getId(), decision.getApproverName(), decision.getApproverEmail(),
                decision.getDecision(), decision.getReason(), decision.getDecidedAt());
    }
}
