package com.cafe.cafe.service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cafe.cafe.domain.ConsumptionLine;
import com.cafe.cafe.domain.Ingredient;
import com.cafe.cafe.domain.IngredientType;
import com.cafe.cafe.domain.Menu;
import com.cafe.cafe.domain.Recipe;
import com.cafe.cafe.domain.Settlement;
import com.cafe.cafe.domain.StockConsumptionCalculator;
import com.cafe.cafe.dto.SettlementItemRequest;
import com.cafe.cafe.dto.SettlementRequest;
import com.cafe.cafe.dto.SettlementResponse;
import com.cafe.cafe.dto.ShortageResponse;
import com.cafe.cafe.dto.UsedIngredientResponse;
import com.cafe.cafe.repository.IngredientRepository;
import com.cafe.cafe.repository.MenuRepository;
import com.cafe.cafe.repository.RecipeRepository;
import com.cafe.cafe.repository.SettlementRepository;


import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class SettlementService {
    
    private final MenuRepository menuRepository;
    private final RecipeRepository recipeRepository;
    private final IngredientRepository ingredientRepository;
    private final SettlementRepository settlementRepository;

        public SettlementResponse settle(SettlementRequest request) {

        List<SettlementItemRequest> soldItems = request.items().stream()
                .filter(item -> item.quantity() > 0)
                .toList();

        List<UUID> menuIds = soldItems.stream()
                .map(SettlementItemRequest::menuId)
                .toList();

        Map<UUID, Menu> menusById = menuRepository.findAllById(menuIds).stream()
                .collect(Collectors.toMap(Menu::getId, menu -> menu));

        List<Menu> menus = new ArrayList<>(menusById.values());
        Map<UUID, List<Recipe>> recipesByMenuId = recipeRepository.findAllByMenuIn(menus).stream()
                .collect(Collectors.groupingBy(recipe -> recipe.getMenu().getId()));

        List<ConsumptionLine> lines = new ArrayList<>();
        int takeoutCups = 0;

        for (SettlementItemRequest item : soldItems) {
            List<Recipe> recipes = recipesByMenuId.getOrDefault(item.menuId(), List.of());
            for (Recipe recipe : recipes) {
                lines.add(new ConsumptionLine(
                        recipe.getIngredient().getId(),
                        recipe.getConsumeAmount(),
                        item.quantity()
                ));
            }
            if (request.takeout()) {
                takeoutCups += item.quantity();
            }
        }

        if (takeoutCups > 0) {
            List<Ingredient> packagings = ingredientRepository.findAllByType(IngredientType.PACKAGING);
            for (Ingredient packaging : packagings) {
                lines.add(new ConsumptionLine(packaging.getId(), 1, takeoutCups));
            }
        }

        Map<UUID, Integer> usageByIngredientId = StockConsumptionCalculator.calculate(lines);

        List<Ingredient> usedIngredients = new ArrayList<>(
                ingredientRepository.findAllById(usageByIngredientId.keySet()));
        usedIngredients.sort(Comparator.comparing(Ingredient::getId));

        List<UsedIngredientResponse> used = new ArrayList<>();
        for (Ingredient ingredient : usedIngredients) {
            int before = ingredient.getAmount();
            int usedAmount = usageByIngredientId.get(ingredient.getId());
            ingredient.decrease(usedAmount);
            used.add(UsedIngredientResponse.of(ingredient, before, usedAmount));
        }

        LocalDateTime settledAt = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
        Settlement settlement = Settlement.create(request.settlementDate(), settledAt);
        for (SettlementItemRequest item : soldItems) {
            Menu menu = menusById.get(item.menuId());
            settlement.addItem(menu, request.takeout(), item.quantity());
        }
        settlementRepository.save(settlement);

        List<ShortageResponse> shortages = ingredientRepository.findShortageIngredients().stream()
                .map(ShortageResponse::from)
                .toList();

        int totalQuantity = soldItems.stream()
                .mapToInt(SettlementItemRequest::quantity)
                .sum();

        return new SettlementResponse(
                settlement.getId(),
                settlement.getSettlementDate(),
                totalQuantity,
                request.takeout(),
                settlement.getSettledAt(),
                used,
                shortages.size(),
                shortages
        );
    }
}
