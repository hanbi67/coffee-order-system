package com.example.coffeeorder.domain.order.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class CreateOrderRequest {

    @NotBlank(message = "사용자 식별값은 필수입니다.")
    private String userKey;

    @NotNull(message = "메뉴 ID는 필수입니다.")
    private Long menuId;
}
