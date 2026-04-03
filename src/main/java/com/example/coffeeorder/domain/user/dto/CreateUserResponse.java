package com.example.coffeeorder.domain.user.dto;

import com.example.coffeeorder.domain.user.entity.User;
import lombok.Getter;

@Getter
public class CreateUserResponse {

    private final Long id;
    private final String userKey;

    private CreateUserResponse(Long id, String userKey) {
        this.id = id;
        this.userKey = userKey;
    }

    public static CreateUserResponse from(User user) {
        return new CreateUserResponse(user.getId(), user.getUserKey());
    }
}
