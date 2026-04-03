package com.example.coffeeorder.domain.point.controller;

import com.example.coffeeorder.common.dto.ApiResponse;
import com.example.coffeeorder.domain.point.dto.ChargePointRequest;
import com.example.coffeeorder.domain.point.dto.ChargePointResponse;
import com.example.coffeeorder.domain.point.service.PointService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/points")
@RequiredArgsConstructor
public class PointController {

    private final PointService pointService;

    /**
     * Body: { "userKey": "user_001", "amount": 10000 }
     */
    @PostMapping("/charge")
    public ResponseEntity<ApiResponse<ChargePointResponse>> charge(
            @Valid @RequestBody ChargePointRequest request) {
        ChargePointResponse response = pointService.charge(request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
