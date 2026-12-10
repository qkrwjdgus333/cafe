package com.cafe.cafe.repository;

import com.cafe.cafe.domain.Ingredient;
import com.cafe.cafe.domain.IngredientType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface IngredientRepository extends JpaRepository<Ingredient, UUID> {
    List<Ingredient> findAllByOrderByIdAsc();

    @Query("select i from Ingredient i where i.amount < i.safeAmount order by i.id")
    List<Ingredient> findShortageIngredients();

    List<Ingredient> findAllByType(IngredientType type);
}
