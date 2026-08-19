package com.cloudprocure.procurement.dto;

import com.cloudprocure.procurement.domain.ApprovalDecisionType;

import java.time.Instant;
import java.util.UUID;

public record ApprovalDecisionResponse(
        UUID id,
        String approverName,
        String approverEmail,
        ApprovalDecisionType decision,
        String reason,
        Instant decidedAt
) {
}
