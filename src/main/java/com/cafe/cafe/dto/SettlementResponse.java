package com.cafe.cafe.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonFormat;

public record SettlementResponse(
    UUID settlementId,
    LocalDate settlementDate,
    int totalQuantity,
    boolean takeout,
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    LocalDateTime settledAt,
    List<UsedIngredientResponse> used,
    int shortageCount,
    List<ShortageResponse> shortages

) {
    
}
