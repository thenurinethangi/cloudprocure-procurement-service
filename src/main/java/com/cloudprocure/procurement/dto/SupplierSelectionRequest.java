package com.cloudprocure.procurement.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record SupplierSelectionRequest(@NotNull UUID supplierId) {
}
