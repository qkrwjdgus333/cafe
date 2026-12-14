package com.cafe.cafe.domain;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class StockConsumptionCalculatorTest {

    private static final UUID BEAN = UUID.randomUUID();
    private static final UUID MILK = UUID.randomUUID();
    private static final UUID CUP = UUID.randomUUID();
    private static final UUID LID = UUID.randomUUID();

    @Test
    @DisplayName("명세서 4장 예시: 아메리카노 40 + 라떼 30, 포장 70잔")
    void specExample(){
        // given
        List<ConsumptionLine> lines = List.of(
            new ConsumptionLine(BEAN, 12, 40),
            new ConsumptionLine(BEAN, 12, 30),
            new ConsumptionLine(MILK,180,30),
            new ConsumptionLine(CUP, 1, 70),
            new ConsumptionLine(LID, 1, 70)
        );

        // when
        Map<UUID, Integer> result = StockConsumptionCalculator.calculate(lines);

        // then
        assertThat(result.get(BEAN)).isEqualTo(882);
        assertThat(result.get(MILK)).isEqualTo(5670);
        assertThat(result.get(CUP)).isEqualTo(74);
        assertThat(result.get(LID)).isEqualTo(74);
    }

    @Test
    @DisplayName("재료별로 합친 뒤 한 번만 올림한다 (메뉴별 올림이면 22가 됨)")
    void roundOnceAfterSum() {
        // given
        List<ConsumptionLine> lines = List.of(
            new ConsumptionLine(BEAN, 10, 1),
            new ConsumptionLine(BEAN, 10, 1)
        );

        // when
        Map<UUID, Integer> result = StockConsumptionCalculator.calculate(lines);

        // then
        assertThat(result.get(BEAN)).isEqualTo(21);
    }

    @Test
    @DisplayName("1.05배가 정수로 나누어떨어지면 더 올리지 않는다")
    void noExtraRoundingWhenExact(){
        // given
        List<ConsumptionLine> lines = List.of(new ConsumptionLine(BEAN, 100, 1));

        // when
        Map<UUID, Integer> result = StockConsumptionCalculator.calculate(lines);

        // then
        assertThat(result.get(BEAN)).isEqualTo(105);

    }

    @Test
    @DisplayName("아주 작은 양도 올림한다")
    void roundUpSmallAmount(){
        // given
        List<ConsumptionLine> lines = List.of(new ConsumptionLine(BEAN, 1, 1));

        // when
        Map<UUID, Integer> result = StockConsumptionCalculator.calculate(lines);

        // then
        assertThat(result.get(BEAN)).isEqualTo(2);
    }

    @Test
    @DisplayName("판매량이 0잔이면 차감량도 0이다")
    void zeroCups(){
        // given
        List<ConsumptionLine> lines = List.of(new ConsumptionLine(BEAN, 12, 0));

        // when
        Map<UUID, Integer> result = StockConsumptionCalculator.calculate(lines);

        // then
        assertThat(result.get(BEAN)).isEqualTo(0);
    }

    @Test
    @DisplayName("줄이 하나도 없으면 결과도 비어 있다")
    void emptyLines(){
        // when
        Map<UUID, Integer> result = StockConsumptionCalculator.calculate(List.of());

        // then
        assertThat(result).isEmpty();
    }
    @Test
    @DisplayName("곱셈이 int 범위를 넘을 경우가 있으니 long으로  계산을 진행한다")
    void noOverflow(){
        // given
        List<ConsumptionLine> lines = List.of(new ConsumptionLine(BEAN, 10_000, 9_999));

        // when
        Map<UUID, Integer> result = StockConsumptionCalculator.calculate(lines);

        // then
        assertThat(result.get(BEAN)).isEqualTo(104_989_500);
    }


    
}
