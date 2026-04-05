package com.example.coffeeorder.domain.order.service;

import com.example.coffeeorder.common.exception.ErrorEnum;
import com.example.coffeeorder.common.exception.ServiceException;
import com.example.coffeeorder.domain.menu.entity.Menu;
import com.example.coffeeorder.domain.menu.repository.MenuRepository;
import com.example.coffeeorder.domain.order.dto.CreateOrderRequest;
import com.example.coffeeorder.domain.order.dto.CreateOrderResponse;
import com.example.coffeeorder.domain.order.entity.Order;
import com.example.coffeeorder.domain.order.event.OrderCompletedEvent;
import com.example.coffeeorder.domain.order.repository.OrderRepository;
import com.example.coffeeorder.domain.point.entity.PointAccount;
import com.example.coffeeorder.domain.point.entity.PointTransaction;
import com.example.coffeeorder.domain.point.repository.PointAccountRepository;
import com.example.coffeeorder.domain.point.repository.PointTransactionRepository;
import com.example.coffeeorder.domain.ranking.service.RankingService;
import com.example.coffeeorder.domain.user.entity.User;
import com.example.coffeeorder.domain.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderTransactionService {
    private final UserRepository userRepository;
    private final MenuRepository menuRepository;
    private final OrderRepository orderRepository;
    private final PointAccountRepository pointAccountRepository;
    private final PointTransactionRepository pointTransactionRepository;
    private final RankingService rankingService;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public CreateOrderResponse createOrder(CreateOrderRequest request) {
        // 유저 조회
        User user = userRepository.findByUserKey(request.getUserKey()).orElseThrow(
                () -> new ServiceException(ErrorEnum.ERR_USER_NOT_FOUND));

        // 메뉴 조회
        Menu menu = menuRepository.findAvailableById(request.getMenuId()).orElseThrow(
                () -> new ServiceException(ErrorEnum.ERR_MENU_NOT_FOUND));

        if (!menu.isAvailable()) {
            throw new ServiceException(ErrorEnum.ERR_MENU_NOT_AVAILABLE);
        }

        // 유저의 포인트 계좌 조회
        PointAccount pointAccount = pointAccountRepository.findByUserId(user.getId()).orElseThrow(
                () -> new ServiceException(ErrorEnum.ERR_POINT_ACCOUNT_NOT_FOUND));

        // 포인트 차감
        pointAccount.deduct(menu.getPrice());

        // 주문 저장
        Order order = Order.create(user.getId(), menu.getId(), menu.getPrice());
        orderRepository.save(order);

        // 포인트 차감 이력 기록
        pointTransactionRepository.save(
                PointTransaction.deduct(pointAccount.getId(), menu.getPrice(), menu.getName())
        );

        log.info("[Order] 주문 완료 - userKey={}, menuId={}, amount={}",
                request.getUserKey(), menu.getId(), menu.getPrice());

        // 인기 메뉴 랭킹 점수 증가
        rankingService.incrementMenuScore(menu.getId());

        // 주문 완료 이벤트 발행 (주문 내역 비동기 데이터 플랫폼 전송)
        eventPublisher.publishEvent(
                OrderCompletedEvent.of(request.getUserKey(), menu.getId(), menu.getPrice())
        );

        return CreateOrderResponse.of(order, request.getUserKey(), menu.getName());
    }
}
