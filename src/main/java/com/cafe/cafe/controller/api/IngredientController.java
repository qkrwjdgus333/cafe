package com.cafe.cafe.controller.api;

import com.cafe.cafe.dto.IngredientFilter;
import com.cafe.cafe.dto.IngredientListResponse;
import com.cafe.cafe.service.IngredientService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class IngredientController {

    private final IngredientService ingredientService;

    @GetMapping("/ingredients")
    public IngredientListResponse getIngredients(@RequestParam(defaultValue = "ALL") IngredientFilter status){
        return ingredientService.getIngredients(status);
    }

}
