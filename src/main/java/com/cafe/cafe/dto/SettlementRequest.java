package com.cafe.cafe.dto;

import java.time.LocalDate;
import java.util.List;


public record SettlementRequest(
    LocalDate settlementDate,
    boolean takeout,
    List<SettlementItemRequest> items
) {
}