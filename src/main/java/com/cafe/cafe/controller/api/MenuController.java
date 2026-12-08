package com.cafe.cafe.controller.api;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cafe.cafe.dto.MenuResponse;
import com.cafe.cafe.service.MenuService;

import lombok.RequiredArgsConstructor;

@RestController 
@RequestMapping("/api")
@RequiredArgsConstructor 
public class MenuController {
    private final MenuService menuService;

    @GetMapping("/menus")
    public List<MenuResponse> getMenus(){
        return menuService.getMenus();
    }
}
