package com.example.coffeeorder.domain.point.entity;

import com.example.coffeeorder.common.entity.Base;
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

    private PointAccount(Long userId) {
        this.userId = userId;
        this.balance = 0;
    }

    public static PointAccount create(Long userId) {
        return new PointAccount(userId);
    }
}
