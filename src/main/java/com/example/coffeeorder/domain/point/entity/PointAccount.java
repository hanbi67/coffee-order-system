package com.example.coffeeorder.domain.point.entity;

import com.example.coffeeorder.common.entity.Base;
import com.example.coffeeorder.common.exception.ErrorEnum;
import com.example.coffeeorder.common.exception.ServiceException;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "point_accounts")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PointAccount extends Base {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false, unique = true)
    private Long userId;

    @Column(name = "balance", nullable = false)
    private int balance;

    // 낙관적 락 구현을 위한 필드 추가
    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    private PointAccount(Long userId) {
        this.userId = userId;
        this.balance = 0;
    }

    public static PointAccount create(Long userId) {
        return new PointAccount(userId);
    }

    // 포인트 충전
    public void charge(int amount) {
        if (amount <= 0) {
            throw new ServiceException(ErrorEnum.ERR_POINT_INVALID_CHARGE_AMOUNT);
        }
        this.balance += amount;
    }

    // 포인트 차감
    public void deduct(int amount) {
        if (this.balance < amount) {
            throw new ServiceException(ErrorEnum.ERR_POINT_INSUFFICIENT, this.balance, amount);
        }
        this.balance -= amount;
    }
}
