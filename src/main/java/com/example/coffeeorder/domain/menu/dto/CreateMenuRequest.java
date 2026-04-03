package com.example.coffeeorder.domain.menu.dto;

import com.example.coffeeorder.domain.menu.enums.MenuCategory;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class CreateMenuRequest {

    @NotBlank(message = "메뉴 이름은 필수입니다.")
    @Size(max = 100, message = "메뉴 이름은 100자 이하여야 합니다.")
    private String name;

    @NotBlank(message = "메뉴 설명은 필수입니다.")
    private String description;

    @Min(value = 1, message = "가격은 1원 이상이어야 합니다.")
    private int price;

    @NotNull(message = "카테고리는 필수입니다.")
    private MenuCategory category;

}
