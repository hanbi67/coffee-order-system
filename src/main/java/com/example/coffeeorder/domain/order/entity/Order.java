package com.example.coffeeorder.domain.order.entity;

import com.example.coffeeorder.common.entity.Base;
import com.example.coffeeorder.domain.order.enums.OrderStatus;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "orders")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Order extends Base {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "menu_id", nullable = false)
    private Long menuId;

    @Column(name = "amount", nullable = false)
    private int amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private OrderStatus status;

    private Order(Long userId, Long menuId, int amount) {
        this.userId = userId;
        this.menuId = menuId;
        this.amount = amount;
        this.status = OrderStatus.COMPLETED;
    }

    /**
     * 주문+결제를 단일 트랜잭션
     * 생성 시점 = 결제 완료 시점
     */
    public static Order create(Long userId, Long menuId, int amount) {
        return new Order(userId, menuId, amount);
    }
}
