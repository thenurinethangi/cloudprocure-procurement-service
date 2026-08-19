package com.cloudprocure.procurement.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record PurchaseRequestItemResponse(
        UUID id,
        String description,
        String category,
        BigDecimal quantity,
        String unit,
        BigDecimal estimatedUnitPrice,
        BigDecimal estimatedTotal,
        UUID preferredSupplierId,
        String notes
) {
}
