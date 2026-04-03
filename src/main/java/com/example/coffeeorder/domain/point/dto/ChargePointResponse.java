package com.example.coffeeorder.domain.point.dto;

import com.example.coffeeorder.domain.point.entity.PointAccount;
import lombok.Getter;

@Getter
public class ChargePointResponse {

    private final String userKey;
    private final int balance;
    private final int charged;

    private ChargePointResponse(String userKey, int balance, int charged) {
        this.userKey = userKey;
        this.balance = balance;
        this.charged = charged;
    }

    public static ChargePointResponse of(String userKey, PointAccount pointAccount, int charged) {
        return new ChargePointResponse(userKey, pointAccount.getBalance(), charged);
    }
}
