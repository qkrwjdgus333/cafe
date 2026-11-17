package com.cafe.cafe.dto;

import com.cafe.cafe.domain.Ingredient;

import java.util.List;

public record IngredientListResponse(
        LastSettlementResponse lastSettlement,
        List<IngredientResponse> ingredients
) {
}
