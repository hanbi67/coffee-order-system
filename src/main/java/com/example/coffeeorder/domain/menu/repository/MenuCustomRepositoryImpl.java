package com.example.coffeeorder.domain.menu.repository;

import static com.example.coffeeorder.domain.menu.entity.QMenu.menu;

import com.example.coffeeorder.domain.menu.entity.Menu;
import com.example.coffeeorder.domain.menu.enums.MenuCategory;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.support.PageableExecutionUtils;

import java.util.List;
import java.util.Optional;


@RequiredArgsConstructor
public class MenuCustomRepositoryImpl implements MenuCustomRepository {

    private final JPAQueryFactory queryFactory;

    private BooleanExpression isAvailable() {
        return menu.isAvailable.isTrue();
    }

    private BooleanExpression categoryEq(MenuCategory category) {
        return category != null ? menu.category.eq(category) : null;
    }

    @Override
    public Page<Menu> findAllAvailable(Pageable pageable) {
        List<Menu> content = queryFactory
                .selectFrom(menu)
                .where(isAvailable())
                .orderBy(menu.category.asc(), menu.name.asc())
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();

        // count 쿼리 분리: 마지막 페이지일 경우 count 쿼리 생략
        JPAQuery<Long> countQuery = queryFactory
                .select(menu.count())
                .from(menu)
                .where(isAvailable());

        return PageableExecutionUtils.getPage(content, pageable, countQuery::fetchOne);
    }

    @Override
    public Page<Menu> findAllAvailableByCategory(MenuCategory category, Pageable pageable) {
        List<Menu> content = queryFactory
                .selectFrom(menu)
                .where(
                        isAvailable(),
                        categoryEq(category)
                )
                .orderBy(menu.name.asc())
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();

        JPAQuery<Long> countQuery = queryFactory
                .select(menu.count())
                .from(menu)
                .where(
                        isAvailable(),
                        categoryEq(category)
                );

        return PageableExecutionUtils.getPage(content, pageable, countQuery::fetchOne);
    }

    @Override
    public Optional<Menu> findAvailableById(Long menuId) {
        return Optional.ofNullable(
                queryFactory
                    .selectFrom(menu)
                    .where(
                            menu.id.eq(menuId),
                            isAvailable()
                    )
                    .fetchOne());
    }
}
