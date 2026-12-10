package com.cafe.cafe.controller.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cafe.cafe.dto.SettlementRequest;
import com.cafe.cafe.dto.SettlementResponse;
import com.cafe.cafe.service.SettlementService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;


@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class SettlementController {
    
    private final SettlementService settlementService;

    @PostMapping("/settlements")
    public ResponseEntity<SettlementResponse> settle(@Valid @RequestBody SettlementRequest request){
        SettlementResponse response = settlementService.settle(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
