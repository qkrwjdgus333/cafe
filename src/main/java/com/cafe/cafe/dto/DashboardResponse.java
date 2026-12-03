package com.cafe.cafe.dto;

import com.cafe.cafe.domain.StockStatus;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record DashboardResponse(
        StockStatus stockStatus,
        int ingredientCount,
        int shortageCount,
        LocalDate today,
        boolean todaySettled,
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        LocalDateTime lastSettledAt,
        List<IngredientResponse> ingredients) {
}
