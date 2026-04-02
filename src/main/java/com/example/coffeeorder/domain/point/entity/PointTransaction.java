package com.example.coffeeorder.domain.point.entity;

import com.example.coffeeorder.common.entity.Base;
import com.example.coffeeorder.domain.point.enums.TransactionType;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "point_transactions")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PointTransaction extends Base {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "account_id", nullable = false)
    private Long accountId;

    @Column(name = "amount", nullable = false)
    private int amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 20)
    private TransactionType type;

    @Column(name = "description", length = 255)
    private String description;

    private PointTransaction(Long accountId, int amount, TransactionType type, String description) {
        this.accountId = accountId;
        this.amount = amount;
        this.type = type;
        this.description = description;
    }

    public static PointTransaction charge(Long accountId, int amount) {
        return new PointTransaction(accountId, amount, TransactionType.CHARGE, "포인트 충전");
    }

    public static PointTransaction deduct(Long accountId, int amount, String menuName) {
        return new PointTransaction(accountId, amount, TransactionType.DEDUCT, menuName + " 주문 결제");
    }
}
