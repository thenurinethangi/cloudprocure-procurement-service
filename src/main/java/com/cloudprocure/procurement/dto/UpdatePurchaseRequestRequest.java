package com.cloudprocure.procurement.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record UpdatePurchaseRequestRequest(
        @NotBlank @Size(max = 200) String title,
        @Size(max = 2000) String description,
        @NotBlank @Size(max = 2000) String businessJustification,
        @NotBlank @Size(max = 50) String costCenterCode,
        @NotNull @Future LocalDate neededByDate
) {
}
