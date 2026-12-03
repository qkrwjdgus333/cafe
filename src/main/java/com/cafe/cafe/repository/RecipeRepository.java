package com.cafe.cafe.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.cafe.cafe.domain.Menu;
import com.cafe.cafe.domain.Recipe;
import java.util.List;


public interface RecipeRepository extends JpaRepository<Recipe, UUID>{

    List<Recipe> findByMenu(Menu menu);
    
}
