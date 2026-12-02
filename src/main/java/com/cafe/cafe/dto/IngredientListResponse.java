package com.cafe.cafe.dto;

import java.util.List;

public record IngredientListResponse(
        LastSettlementResponse lastSettlement,
        List<IngredientResponse> ingredients
) {
}
