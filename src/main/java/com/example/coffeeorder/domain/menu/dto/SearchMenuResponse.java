package com.example.coffeeorder.domain.menu.dto;

import com.example.coffeeorder.domain.menu.entity.Menu;
import lombok.Getter;

@Getter
public class SearchMenuResponse {
    private final Long id;
    private final String name;
    private final String description;
    private final int price;
    private final String category;
    private final boolean isAvailable;

    private SearchMenuResponse(Menu menu) {
        this.id = menu.getId();
        this.name = menu.getName();
        this.description = menu.getDescription();
        this.price = menu.getPrice();
        this.category = menu.getCategory().getDisplayName();
        this.isAvailable = menu.isAvailable();
    }

    public static SearchMenuResponse from(Menu menu) {
        return new SearchMenuResponse(menu);
    }
}
