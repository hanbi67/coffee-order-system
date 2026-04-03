package com.example.coffeeorder.domain.menu.repository;

import com.example.coffeeorder.domain.menu.entity.Menu;
import com.example.coffeeorder.domain.menu.enums.MenuCategory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface MenuCustomRepository {
    // 전체 메뉴 페이징 조회
    Page<Menu> findAllAvailable(Pageable pageable);

    // 카테고리별 메뉴 페이징 조회
    Page<Menu> findAllAvailableByCategory(MenuCategory category, Pageable pageable);

    // 단건 메뉴 조회
    Optional<Menu> findAvailableById(Long menuId);
}
