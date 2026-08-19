package com.cloudprocure.procurement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RequiredReasonRequest(@NotBlank @Size(max = 1000) String reason) {
}
