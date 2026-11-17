package com.cafe.cafe.dto;

import com.cafe.cafe.domain.Settlement;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record LastSettlementResponse(
        LocalDate settlementDate,
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        LocalDateTime settledAt
) {


    public static LastSettlementResponse from(Settlement response){
        return new LastSettlementResponse(response.getSettlementDate(),response.getSettledAt());
    }
}
