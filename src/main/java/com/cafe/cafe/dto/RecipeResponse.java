package com.cafe.cafe.dto;

import java.util.UUID;

import com.cafe.cafe.domain.Recipe;

public record RecipeResponse(
    UUID ingredientId,
    String ingredientName,
    String unit,
    int consumeAmount
) {
    public static RecipeResponse from(Recipe recipe){
        return new RecipeResponse(
            recipe.getIngredient().getId(),
            recipe.getIngredient().getName(),
            recipe.getIngredient().getUnit(),
            recipe.getConsumeAmount()
        );
    }
}
