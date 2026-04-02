package com.example.coffeeorder.domain.order.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum OrderStatus {
    COMPLETED, // 결제 완료
    CANCELLED  // 취소
}
