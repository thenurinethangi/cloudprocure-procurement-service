package com.cloudprocure.procurement.dto;

import com.cloudprocure.procurement.domain.PurchaseRequestStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record PurchaseRequestResponse(
        UUID id,
        String requestNumber,
        String title,
        String description,
        String businessJustification,
        UUID departmentId,
        String costCenterCode,
        String requesterName,
        String requesterEmail,
        String currency,
        BigDecimal estimatedTotal,
        LocalDate neededByDate,
        PurchaseRequestStatus status,
        UUID selectedSupplierId,
        String cancellationReason,
        Instant createdAt,
        Instant updatedAt,
        long version,
        List<PurchaseRequestItemResponse> items,
        List<ApprovalDecisionResponse> approvalDecisions
) {
}
