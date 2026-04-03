package com.example.coffeeorder.domain.point.service;

import com.example.coffeeorder.common.annotation.OptimisticLock;
import com.example.coffeeorder.domain.point.dto.ChargePointRequest;
import com.example.coffeeorder.domain.point.dto.ChargePointResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class PointService {

    private final PointTransactionService pointTransactionService;

    /**
     * 포인트 충전 - 낙관적 락 적용
     */
    @OptimisticLock
    public ChargePointResponse charge(ChargePointRequest request) {
        return pointTransactionService.charge(request);
    }
}
