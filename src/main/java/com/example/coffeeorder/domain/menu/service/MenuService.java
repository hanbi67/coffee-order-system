package com.example.coffeeorder.domain.menu.service;

import com.example.coffeeorder.common.dto.PageResponse;
import com.example.coffeeorder.common.exception.ErrorEnum;
import com.example.coffeeorder.common.exception.ServiceException;
import com.example.coffeeorder.domain.menu.dto.CreateMenuRequest;
import com.example.coffeeorder.domain.menu.dto.CreateMenuResponse;
import com.example.coffeeorder.domain.menu.dto.SearchMenuResponse;
import com.example.coffeeorder.domain.menu.entity.Menu;
import com.example.coffeeorder.domain.menu.enums.MenuCategory;
import com.example.coffeeorder.domain.menu.repository.MenuRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MenuService {

    private final MenuRepository menuRepository;

    @Transactional
    public CreateMenuResponse createMenu(CreateMenuRequest request) {
        if (menuRepository.existsByName(request.getName())) {
            throw new ServiceException(ErrorEnum.ERR_MENU_DUPLICATE_NAME);
        }

        Menu menu = Menu.create(
                request.getName(),
                request.getDescription(),
                request.getPrice(),
                request.getCategory()
        );
        menuRepository.save(menu);
        return CreateMenuResponse.from(menu);
    }

    /**
     * 전체 메뉴 페이징 조회 또는 카테고리별 페이징 조회
     * category 파라미터가 없으면 전체 조회
     */
    @Transactional(readOnly = true)
    public PageResponse<SearchMenuResponse> getAllMenus(MenuCategory category, Pageable pageable) {
        Page<Menu> menus = category != null
                ? menuRepository.findAllAvailableByCategory(category, pageable)
                : menuRepository.findAllAvailable(pageable);

        return PageResponse.of(menus.map(SearchMenuResponse::from));
    }

    @Transactional(readOnly = true)
    public SearchMenuResponse getMenu(Long menuId) {
        Menu menu = menuRepository.findAvailableById(menuId).orElseThrow(
                () -> new ServiceException(ErrorEnum.ERR_MENU_NOT_FOUND));
        return SearchMenuResponse.from(menu);
    }
}
