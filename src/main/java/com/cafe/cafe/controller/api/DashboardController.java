package com.cafe.cafe.controller.api;

import com.cafe.cafe.dto.DashboardResponse;
import com.cafe.cafe.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashBoardService;

    @GetMapping("/dashboard")
    public DashboardResponse getDashboard(){
        return dashBoardService.getDashboard();
    }
}
