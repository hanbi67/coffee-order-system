package com.example.coffeeorder.domain.ranking.constants;

public final class RankingKeyConstants {

    private RankingKeyConstants() {}

    // 날짜별 랭킹 키 prefix
    public static final String MENU_RANKING_DAILY_KEY = "ranking:menu:daily:";

    // ZUNIONSTORE 결과 임시 저장 키
    public static final String MENU_RANKING_UNION_KEY = "ranking:menu:union:7days";
}
