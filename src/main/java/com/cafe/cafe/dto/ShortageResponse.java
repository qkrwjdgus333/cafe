package com.cafe.cafe.dto;

import java.util.UUID;

import com.cafe.cafe.domain.Ingredient;

public record ShortageResponse(
    UUID ingredientId,
    String ingredientName,
    String unit,
    int amount,
    int safeAmount,
    int lackAmount
) {
    public static ShortageResponse from(Ingredient ingredient){
        return new ShortageResponse(
            ingredient.getId(),
            ingredient.getName(),
            ingredient.getUnit(),
            ingredient.getAmount(), 
            ingredient.getSafeAmount(),
            ingredient.lackAmount()
        );
    }
}
