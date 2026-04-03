package com.example.coffeeorder.domain.menu.controller;

import com.example.coffeeorder.common.dto.ApiResponse;
import com.example.coffeeorder.common.dto.PageResponse;
import com.example.coffeeorder.domain.menu.dto.CreateMenuRequest;
import com.example.coffeeorder.domain.menu.dto.CreateMenuResponse;
import com.example.coffeeorder.domain.menu.dto.SearchMenuResponse;
import com.example.coffeeorder.domain.menu.enums.MenuCategory;
import com.example.coffeeorder.domain.menu.service.MenuService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/menus")
@RequiredArgsConstructor
public class MenuController {
    private final MenuService menuService;

    @PostMapping
    public ResponseEntity<ApiResponse<CreateMenuResponse>> createUser(@Valid @RequestBody CreateMenuRequest request) {
        CreateMenuResponse response = menuService.createMenu(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response));
    }

    /**
     * 전체 메뉴 페이징 조회 - GET /api/menus?page=0&size=10
     * 카테고리별 페이징 조회 - GET /api/menus?category=COFFEE&page=0&size=10
     */
    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<SearchMenuResponse>>> getMenus(
            @RequestParam(required = false) MenuCategory category,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        PageResponse<SearchMenuResponse> response = menuService.getAllMenus(category, pageable);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * 단건 메뉴 조회 - GET /api/menus/{menuId}
     */
    @GetMapping("/{menuId}")
    public ResponseEntity<ApiResponse<SearchMenuResponse>> getMenu(@PathVariable Long menuId) {
        SearchMenuResponse response = menuService.getMenu(menuId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }


}
