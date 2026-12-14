package com.cafe.cafe.dto;

import java.util.UUID;

public record SettlementItemRequest(
    UUID menuId,
    Integer quantity
) {
}
