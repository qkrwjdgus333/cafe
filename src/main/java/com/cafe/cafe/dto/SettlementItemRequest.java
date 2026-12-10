package com.cafe.cafe.dto;

import java.util.UUID;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record SettlementItemRequest(
    @NotNull UUID menuId,
    @NotNull @Min(0) @Max(9999) Integer quantity
) {
}
