package com.cafe.cafe.service;

import com.cafe.cafe.domain.Ingredient;
import com.cafe.cafe.domain.Settlement;
import com.cafe.cafe.domain.StockStatus;
import com.cafe.cafe.dto.DashboardResponse;
import com.cafe.cafe.dto.IngredientResponse;
import com.cafe.cafe.repository.IngredientRepository;
import com.cafe.cafe.repository.SettlementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardService {

    private final IngredientRepository ingredientRepository;
    private final SettlementRepository settlementRepository;

    public DashboardResponse getDashboard(){
        List<Ingredient> ingredients = ingredientRepository.findAllByOrderByIdAsc();

        List<IngredientResponse> responses = ingredients.stream().map(IngredientResponse::from)
                .toList();

        int shortageCount = (int) ingredients.stream().filter(ingredient -> ingredient.isShortage())
                .count();

        StockStatus stockStatus = (shortageCount > 0)? StockStatus.SHORTAGE : StockStatus.NORMAL;

        LocalDate today = LocalDate.now();

        boolean todaySettled = settlementRepository.existsBySettlementDate(today);

        LocalDateTime lastSettledAt = settlementRepository.findTopByOrderBySettledAtDesc()
                .map(Settlement::getSettledAt).orElse(null);


        return new DashboardResponse(
                stockStatus,
                ingredients.size(),
                shortageCount,
                today,
                todaySettled,
                lastSettledAt,
                responses
        );
    }
}
