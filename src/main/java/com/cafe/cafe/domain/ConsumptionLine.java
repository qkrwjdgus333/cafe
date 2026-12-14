package com.cafe.cafe.domain;

import java.util.UUID;

public record ConsumptionLine(
    UUID ingredientId,
    int amountPerCup,
    int cups
) {
}
