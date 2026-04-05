package com.example.coffeeorder.domain.order.event;

import com.example.coffeeorder.domain.order.client.DataPlatformClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderEventListener {

    private final DataPlatformClient dataPlatformClient;

    /**
     * 주문 트랜잭션 커밋 완료 후 데이터 플랫폼 비동기 전송
     *
     * AFTER_COMMIT: 트랜잭션 커밋 성공 후에만 실행
     *
     * @Async: 별도 스레드에서 실행
     * - 전송 지연이 주문 응답에 영향 없음
     * - 전송 실패해도 이미 커밋된 주문에 영향 없음
     */
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleOrderCompleted(OrderCompletedEvent event) {
        try {
            dataPlatformClient.send(event.getUserKey(), event.getMenuId(), event.getAmount());
        } catch (Exception e) {
            log.error("[DataPlatform] 전송 실패 - userKey={}, menuId={}, error={}",
                    event.getUserKey(), event.getMenuId(), e.getMessage());
        }
    }

}
