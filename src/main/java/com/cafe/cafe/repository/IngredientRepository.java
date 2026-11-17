package com.cafe.cafe.repository;

import com.cafe.cafe.domain.Ingredient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface IngredientRepository extends JpaRepository<Ingredient, UUID> {
    List<Ingredient> findAllByOrderByIdAsc();
}
