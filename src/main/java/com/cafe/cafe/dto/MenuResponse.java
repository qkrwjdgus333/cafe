package com.cafe.cafe.dto;

import java.util.List;
import java.util.UUID;

import com.cafe.cafe.domain.Menu;

public record MenuResponse(
    UUID menuId,
    String menuName,
    String imageUrl,
    List<RecipeResponse> recipes
) {
    public static MenuResponse of(Menu menu, List<RecipeResponse> recipes){
        return new MenuResponse(menu.getId(), menu.getName(), menu.getUrl(), recipes);
    }
}
