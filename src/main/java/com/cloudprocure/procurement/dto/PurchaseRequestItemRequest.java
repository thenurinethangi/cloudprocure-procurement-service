package com.cloudprocure.procurement.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.UUID;

public record PurchaseRequestItemRequest(
        @NotBlank @Size(max = 500) String description,
        @NotBlank @Size(max = 100) String category,
        @NotNull @DecimalMin(value = "0.0001") @Digits(integer = 15, fraction = 4) BigDecimal quantity,
        @NotBlank @Size(max = 30) String unit,
        @NotNull @DecimalMin("0.00") @Digits(integer = 17, fraction = 2) BigDecimal estimatedUnitPrice,
        UUID preferredSupplierId,
        @Size(max = 1000) String notes
) {
}
