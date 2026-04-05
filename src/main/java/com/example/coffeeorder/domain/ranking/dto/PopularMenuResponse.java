package com.example.coffeeorder.domain.ranking.dto;

import lombok.Getter;

@Getter
public class PopularMenuResponse {

    private final Long menuId;
    private final String menuName;
    private final int orderCount;
    private final int rank;

    private PopularMenuResponse(Long menuId, String menuName, int orderCount, int rank) {
        this.menuId = menuId;
        this.menuName = menuName;
        this.orderCount = orderCount;
        this.rank = rank;
    }

    public static PopularMenuResponse of(Long menuId, String menuName, int orderCount, int rank) {
        return new PopularMenuResponse(menuId, menuName, orderCount, rank);
    }
}
