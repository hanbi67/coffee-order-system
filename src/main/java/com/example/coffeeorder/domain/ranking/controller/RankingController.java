package com.example.coffeeorder.domain.ranking.controller;

import com.example.coffeeorder.common.dto.ApiResponse;
import com.example.coffeeorder.domain.ranking.dto.SearchPopularMenuResponse;
import com.example.coffeeorder.domain.ranking.service.RankingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/ranking")
@RequiredArgsConstructor
public class RankingController {

    private final RankingService rankingService;

    // 최근 7일간 가장 인기있는 메뉴 3개 조회
    @GetMapping("/menu")
    public ResponseEntity<ApiResponse<List<SearchPopularMenuResponse>>> getPopularMenus() {
        List<SearchPopularMenuResponse> response = rankingService.getPopularMenus();
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
