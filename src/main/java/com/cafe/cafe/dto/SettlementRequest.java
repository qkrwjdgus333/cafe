package com.cafe.cafe.dto;

import java.time.LocalDate;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;


public record SettlementRequest(
    @NotNull LocalDate settlementDate,
    Boolean takeout,
    @NotEmpty List<@Valid SettlementItemRequest> items
) {
    public SettlementRequest {
        if (takeout == null) {
            takeout = false;
        }
    }
}