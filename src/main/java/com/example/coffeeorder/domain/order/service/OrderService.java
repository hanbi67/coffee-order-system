package com.example.coffeeorder.domain.order.service;

import com.example.coffeeorder.common.annotation.RedissonLock;
import com.example.coffeeorder.domain.order.dto.CreateOrderRequest;
import com.example.coffeeorder.domain.order.dto.CreateOrderResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderTransactionService orderTransactionService;

    @RedissonLock(key = "'order:user:' + #request.userKey")
    public CreateOrderResponse createOrder(CreateOrderRequest request) {
        return orderTransactionService.createOrder(request);
    }
}
