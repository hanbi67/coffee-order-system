package com.example.coffeeorder.domain.point.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum TransactionType {
    CHARGE,  // 충전
    DEDUCT   // 차감 (주문 결제)
}
