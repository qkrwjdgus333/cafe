package com.cafe.cafe.service;

import com.cafe.cafe.domain.Ingredient;
import com.cafe.cafe.dto.IngredientFilter;
import com.cafe.cafe.dto.IngredientListResponse;
import com.cafe.cafe.dto.IngredientResponse;
import com.cafe.cafe.dto.LastSettlementResponse;
import com.cafe.cafe.repository.IngredientRepository;
import com.cafe.cafe.repository.SettlementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class IngredientService {

    private final IngredientRepository ingredientRepository;
    private final SettlementRepository settlementRepository;

    public IngredientListResponse getIngredients(IngredientFilter filter){
        List<Ingredient> ingredients = ingredientRepository.findAllByOrderByIdAsc();

        List<IngredientResponse> responses = ingredients.stream()
                .filter(ingredient -> filter == IngredientFilter.ALL || ingredient.isShortage())   // ①
                .map(IngredientResponse::from)
                .toList();

        LastSettlementResponse lastResponse = settlementRepository.findTopByOrderBySettledAtDesc()
                .map(LastSettlementResponse::from).orElse(null);

        return new IngredientListResponse(lastResponse, responses);
    }
}
