package com.example.coffeeorder.domain.menu.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum MenuCategory {
    COFFEE("커피"),
    TEA("티"),
    ADE("에이드"),
    DESSERT("디저트");

    private final String displayName;
}
