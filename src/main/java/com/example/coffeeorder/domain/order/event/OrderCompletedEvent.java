package com.example.coffeeorder.domain.order.event;

import lombok.Getter;

@Getter
public class OrderCompletedEvent {

    private final String userKey;
    private final Long menuId;
    private final int amount;

    private OrderCompletedEvent(String userKey, Long menuId, int amount) {
        this.userKey = userKey;
        this.menuId = menuId;
        this.amount = amount;
    }

    public static OrderCompletedEvent of(String userKey, Long menuId, int amount) {
        return new OrderCompletedEvent(userKey, menuId, amount);
    }
}
