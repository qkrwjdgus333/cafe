package com.cafe.cafe.dto;

import java.util.UUID;

import com.cafe.cafe.domain.Ingredient;

public record UsedIngredientResponse(
        UUID ingredientId,
        String ingredientName,
        String unit,
        int before,
        int used,
        int after
) {
    public static UsedIngredientResponse of(Ingredient ingredient, int before, int used) {    // ③
        return new UsedIngredientResponse(
                ingredient.getId(),
                ingredient.getName(),
                ingredient.getUnit(),
                before,
                used,
                ingredient.getAmount()
        );
    }
}
