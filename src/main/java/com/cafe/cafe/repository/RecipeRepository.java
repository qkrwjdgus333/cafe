package com.cafe.cafe.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.cafe.cafe.domain.Menu;
import com.cafe.cafe.domain.Recipe;
import java.util.List;


public interface RecipeRepository extends JpaRepository<Recipe, UUID>{
    
    @EntityGraph (attributePaths = {"ingredient"})
    List<Recipe> findAllByMenuIn(List<Menu> menus);
    
}
