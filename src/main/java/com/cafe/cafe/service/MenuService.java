package com.cafe.cafe.service;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cafe.cafe.domain.Menu;
import com.cafe.cafe.domain.Recipe;
import com.cafe.cafe.dto.MenuResponse;
import com.cafe.cafe.dto.RecipeResponse;
import com.cafe.cafe.repository.MenuRepository;
import com.cafe.cafe.repository.RecipeRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service 
@RequiredArgsConstructor
@Transactional (readOnly = true)
public class MenuService {

    private final MenuRepository menuRepository;
    private final RecipeRepository recipeRepository;

    public List<MenuResponse> getMenus() {
        
        List<Menu> menus = menuRepository.findAllByOrderByIdAsc();
        if(menus.isEmpty()){
            return List.of();
        }

        Map<UUID, List<Recipe>> recipesByMenuId = recipeRepository.findAllByMenuIn(menus).stream()
                .collect(Collectors.groupingBy(recipe -> recipe.getMenu().getId()));

        List<MenuResponse> responses = new ArrayList<>();

        for(Menu menu : menus) {
            List<Recipe> recipes = recipesByMenuId.getOrDefault(menu.getId(), List.of());

            if(recipes.isEmpty()){
                log.warn("레시피가 없는 메뉴라 목록에서 제외합니다: {}", menu.getName());
                continue;
            }

            List<RecipeResponse> recipeResponses = recipes.stream().map(RecipeResponse::from).toList();

            responses.add(MenuResponse.of(menu,recipeResponses));
        }
        return responses;
    }
}