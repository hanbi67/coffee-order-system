package com.example.coffeeorder.domain.order.dto;

import com.example.coffeeorder.domain.order.entity.Order;
import lombok.Getter;

@Getter
public class CreateOrderResponse {

    private final Long orderId;
    private final String userKey;
    private final Long menuId;
    private final String menuName;
    private final int amount;
    private final String status;

    private CreateOrderResponse(Long orderId, String userKey, Long menuId,
                                String menuName, int amount, String status) {
        this.orderId = orderId;
        this.userKey = userKey;
        this.menuId = menuId;
        this.menuName = menuName;
        this.amount = amount;
        this.status = status;
    }

    public static CreateOrderResponse of(Order order, String userKey, String menuName) {
        return new CreateOrderResponse(
                order.getId(),
                userKey,
                order.getMenuId(),
                menuName,
                order.getAmount(),
                order.getStatus().name()
        );
    }
}
