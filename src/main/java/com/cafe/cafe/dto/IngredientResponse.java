package com.cafe.cafe.dto;

import com.cafe.cafe.domain.Ingredient;
import com.cafe.cafe.domain.StockStatus;

import java.util.UUID;

public record IngredientResponse(
        UUID ingredientId,
        String ingredientName,
        String unit,
        int amount,
        int safeAmount,
        StockStatus status
) {

    public static IngredientResponse from(Ingredient ingredient){
        return new IngredientResponse(
                ingredient.getId(),
                ingredient.getName(),
                ingredient.getUnit(),
                ingredient.getAmount(),
                ingredient.getSafeAmount(),
                ingredient.stockStatus()
        );
    }
}
