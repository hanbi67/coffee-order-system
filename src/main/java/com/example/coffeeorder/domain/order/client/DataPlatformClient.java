package com.example.coffeeorder.domain.order.client;

public interface DataPlatformClient {
    void send(String userKey, Long menuId, int amount);
}
