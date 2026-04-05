package com.example.coffeeorder.domain.order.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class MockDataPlatformClient implements DataPlatformClient {

    /**
     * 데이터 플랫폼 Mock 구현체
     */
    @Override
    public void send(String userKey, Long menuId, int amount) {
        log.info("[DataPlatform] 주문 데이터 전송 - userKey={}, menuId={}, amount={}", userKey, menuId, amount);
    }
}
