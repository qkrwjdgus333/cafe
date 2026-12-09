package com.cafe.cafe.domain;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class StockConsumptionCalculator {
    
    private static final int LOSS_RATE_PERCENTAGE = 5;

    private StockConsumptionCalculator(){

    }
      /** 줄 목록 → 재료별 최종 차감량 (재료별로 먼저 합친 뒤, 로스율은 한 번만 적용) */
    public static Map<UUID, Integer> calculate(List<ConsumptionLine> lines){
        // 1. 재료별로 "1잔당 양 × 잔 수"를 합친다 (long으로)
        Map<UUID, Long> rawTotals = new HashMap<>();
        for(ConsumptionLine line : lines){
            long amount = (long) line.amountPerCup() * line.cups();
            rawTotals.merge(line.ingredientId(), amount, Long::sum);
        }
        // 2. 재료마다 로스율 적용 + 올림
        Map<UUID, Integer> result = new HashMap<>();
        for(Map.Entry<UUID, Long> entry : rawTotals.entrySet()){
            result.put(entry.getKey(), applyLossRate(entry.getValue()));
        }


        return result;
    }

    static int applyLossRate(long rawTotal) {
        long withLoss = (rawTotal * (100 + LOSS_RATE_PERCENTAGE) + 99) / 100;    // ④
        return (int) withLoss;
    }


}
