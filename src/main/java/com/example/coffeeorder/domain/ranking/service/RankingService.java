package com.example.coffeeorder.domain.ranking.service;

import com.example.coffeeorder.domain.menu.entity.Menu;
import com.example.coffeeorder.domain.menu.repository.MenuRepository;
import com.example.coffeeorder.domain.ranking.dto.SearchPopularMenuResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import static com.example.coffeeorder.domain.ranking.constants.RankingKeyConstants.MENU_RANKING_DAILY_KEY;
import static com.example.coffeeorder.domain.ranking.constants.RankingKeyConstants.MENU_RANKING_UNION_KEY;

@Slf4j
@Service
@RequiredArgsConstructor
public class RankingService {

    private final StringRedisTemplate stringRedisTemplate;
    private final MenuRepository menuRepository;

    // 상위 N개
    private static final int TOP_COUNT = 3;
    // 최근 N일
    private static final int DAYS = 7;


    /**
     * 최근 7일 키 목록 생성
     */
    private List<String> getLast7DaysKeys(LocalDate standardDate) {
        List<String> keys = new ArrayList<>();
        for (int i = DAYS - 1; i >= 0; i--) {
            keys.add(MENU_RANKING_DAILY_KEY + standardDate.minusDays(i));
        }
        return keys;
    }

    /**
     * 주문 성공 시 해당 날짜 키의 menuId score +1
     *
     * 키 TTL = 8일 설정
     * → 7일치 집계에 필요한 기간보다 하루 더 유지 후 자동 삭제
     */
    public void incrementMenuScore(Long menuId) {
        String todayKey = MENU_RANKING_DAILY_KEY + LocalDate.now();

        boolean isNewKey = Boolean.FALSE.equals(stringRedisTemplate.hasKey(todayKey));

        stringRedisTemplate.opsForZSet()
                .incrementScore(todayKey, String.valueOf(menuId), 1);

        // 오늘 첫 번째 주문일 때만 TTL 설정
        // 이후 주문에서는 TTL을 불필요하게 갱신하지 않음
        if (isNewKey) {
            stringRedisTemplate.expire(todayKey, Duration.ofDays(DAYS + 1));
        }

        log.warn("[Ranking] 메뉴 점수 증가 - key={}, menuId={}", todayKey, menuId);
    }

    /**
     * 최근 7일간 인기 메뉴 상위 3개 조회
     */
    public List<SearchPopularMenuResponse> getPopularMenus() {
        // 최근 7일 키 목록 생성
        List<String> keys = getLast7DaysKeys(LocalDate.now());

        // Redis에 존재하는 키만 필터링
        List<String> existingKeys = keys.stream()
                .filter(key -> Boolean.TRUE.equals(stringRedisTemplate.hasKey(key)))
                .toList();

        if (existingKeys.isEmpty()) {
            return Collections.emptyList();
        }

        // ZUNIONSTORE로 7일치 score 합산
        // 여러 Sorted Set의 score를 합산해서 destination 키에 저장
        stringRedisTemplate.opsForZSet().unionAndStore(
                existingKeys.get(0),
                existingKeys.subList(1, existingKeys.size()),
                MENU_RANKING_UNION_KEY
        );

        // 상위 3개 추출
        Set<ZSetOperations.TypedTuple<String>> result =
                stringRedisTemplate.opsForZSet()
                        .reverseRangeWithScores(MENU_RANKING_UNION_KEY, 0, TOP_COUNT - 1);

        if (result == null || result.isEmpty()) {
            return Collections.emptyList();
        }

        // menuId로 메뉴 이름 조회 후 응답
        List<SearchPopularMenuResponse> response = new ArrayList<>();
        int rank = 1;

        for (ZSetOperations.TypedTuple<String> tuple : result) {
            Long menuId = Long.parseLong(tuple.getValue());
            int orderCount = tuple.getScore() != null ? tuple.getScore().intValue() : 0;

            String menuName = menuRepository.findById(menuId)
                    .map(Menu::getName)
                    .orElse("알 수 없는 메뉴");

            response.add(SearchPopularMenuResponse.of(menuId, menuName, orderCount, rank));
            rank++;
        }

        return response;
    }

}
