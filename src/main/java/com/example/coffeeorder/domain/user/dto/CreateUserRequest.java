package com.example.coffeeorder.domain.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class CreateUserRequest {

    @NotBlank(message = "사용자 식별값은 필수입니다.")
    @Size(max = 100, message = "사용자 식별값은 100자 이하여야 합니다.")
    private String userKey;
}
