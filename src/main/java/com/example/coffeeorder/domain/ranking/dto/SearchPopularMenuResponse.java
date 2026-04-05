package com.example.coffeeorder.domain.ranking.dto;

import lombok.Getter;

@Getter
public class SearchPopularMenuResponse {

    private final Long menuId;
    private final String menuName;
    private final int orderCount;
    private final int rank;

    private SearchPopularMenuResponse(Long menuId, String menuName, int orderCount, int rank) {
        this.menuId = menuId;
        this.menuName = menuName;
        this.orderCount = orderCount;
        this.rank = rank;
    }

    public static SearchPopularMenuResponse of(Long menuId, String menuName, int orderCount, int rank) {
        return new SearchPopularMenuResponse(menuId, menuName, orderCount, rank);
    }
}
