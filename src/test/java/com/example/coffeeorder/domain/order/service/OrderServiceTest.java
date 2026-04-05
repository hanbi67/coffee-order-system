package com.example.coffeeorder.domain.order.service;

import com.example.coffeeorder.domain.menu.entity.Menu;
import com.example.coffeeorder.domain.menu.enums.MenuCategory;
import com.example.coffeeorder.domain.menu.repository.MenuRepository;
import com.example.coffeeorder.domain.order.dto.CreateOrderRequest;
import com.example.coffeeorder.domain.order.dto.CreateOrderResponse;
import com.example.coffeeorder.domain.order.repository.OrderRepository;
import com.example.coffeeorder.domain.point.entity.PointAccount;
import com.example.coffeeorder.domain.point.repository.PointAccountRepository;
import com.example.coffeeorder.domain.point.repository.PointTransactionRepository;
import com.example.coffeeorder.domain.user.entity.User;
import com.example.coffeeorder.domain.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class OrderServiceTest {

    @Autowired
    private OrderService orderService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MenuRepository menuRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private PointAccountRepository pointAccountRepository;

    @Autowired
    private PointTransactionRepository pointTransactionRepository;

    private User savedUser;
    private Menu savedMenu;

    private static final int MENU_PRICE = 4500;
    private static final int INITIAL_BALANCE = 50000;

    @BeforeEach
    void setUp() {
        pointTransactionRepository.deleteAll();
        orderRepository.deleteAll();
        pointAccountRepository.deleteAll();
        menuRepository.deleteAll();
        userRepository.deleteAll();

        savedUser = userRepository.save(User.create("test_user"));
        savedMenu = menuRepository.save(
                Menu.create("아메리카노", "진한 에스프레소", MENU_PRICE, MenuCategory.COFFEE)
        );

        PointAccount account = PointAccount.create(savedUser.getId());
        account.charge(INITIAL_BALANCE);
        pointAccountRepository.save(account);
    }

    @Test
    @DisplayName("동시성 테스트 - 1번 주문 가능한 잔액일 때 동시에 5번 요청 시 1번만 성공")
    void order_concurrency_only_one_success() throws InterruptedException {
        // given
        // 잔액: 4500원(메뉴 가격도 4500원)
        PointAccount account = pointAccountRepository.findByUserId(savedUser.getId()).orElseThrow();
        account.deduct(INITIAL_BALANCE - MENU_PRICE);
        pointAccountRepository.save(account);

        int threadCount = 5;
        ExecutorService executorService = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failCount = new AtomicInteger(0);

        // when - 5개 스레드가 동시에 주문
        for (int i = 0; i < threadCount; i++) {
            executorService.submit(() -> {
                try {
                    orderService.createOrder(new CreateOrderRequest("test_user", savedMenu.getId()));
                    successCount.incrementAndGet();
                } catch (Exception e) {
                    failCount.incrementAndGet();
                } finally {
                    latch.countDown();
                }
            });
        }
        latch.await();
        executorService.shutdown();

        // then - 1번만 성공, 4번은 실패, 잔액 0원, 주문 1건만 저장
        PointAccount result = pointAccountRepository.findByUserId(savedUser.getId()).orElseThrow();
        assertThat(successCount.get()).isEqualTo(1);
        assertThat(failCount.get()).isEqualTo(4);
        assertThat(result.getBalance()).isEqualTo(0);
        assertThat(orderRepository.count()).isEqualTo(1);
    }

    @Test
    @DisplayName("동시성 테스트 - 잔액 충분 시 분산 락으로 순차 처리되어 잔액이 정확히 차감")
    void order_concurrency_balance_accurate() throws InterruptedException {
        // given - 잔액 50000원, 4500원 메뉴 5번 주문 가능
        int threadCount = 5;
        ExecutorService executorService = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);
        AtomicInteger successCount = new AtomicInteger(0);

        // when
        for (int i = 0; i < threadCount; i++) {
            executorService.submit(() -> {
                try {
                    orderService.createOrder(new CreateOrderRequest("test_user", savedMenu.getId()));
                    successCount.incrementAndGet();
                } catch (Exception e) {
                    // 락 획득 실패
                } finally {
                    latch.countDown();
                }
            });
        }
        latch.await();
        executorService.shutdown();

        // then - 성공한 주문 수만큼 포인트 차감
        PointAccount result = pointAccountRepository.findByUserId(savedUser.getId()).orElseThrow();
        int expectedBalance = INITIAL_BALANCE - (successCount.get() * MENU_PRICE);

        // 실제 잔액 == 기대 잔액
        assertThat(result.getBalance()).isEqualTo(expectedBalance);

        // 저장된 주문 수 == 성공 횟수
        assertThat(orderRepository.count()).isEqualTo(successCount.get());
    }

    @Test
    @DisplayName("주문 성공 - 포인트가 메뉴 가격만큼 차감")
    void order_success_point_deducted() {
        // given
        CreateOrderRequest request = new CreateOrderRequest("test_user", savedMenu.getId());

        // when
        CreateOrderResponse response = orderService.createOrder(request);

        // then
        assertThat(response.getAmount()).isEqualTo(MENU_PRICE);
        assertThat(response.getMenuName()).isEqualTo("아메리카노");
        assertThat(response.getStatus()).isEqualTo("COMPLETED");

        PointAccount result = pointAccountRepository.findByUserId(savedUser.getId()).orElseThrow();
        assertThat(result.getBalance()).isEqualTo(INITIAL_BALANCE - MENU_PRICE);
    }

    @Test
    @DisplayName("주문 성공 - 포인트 차감 이력 기록")
    void order_success_transaction_logged() {
        // given
        CreateOrderRequest request = new CreateOrderRequest("test_user", savedMenu.getId());

        // when
        orderService.createOrder(request);

        // then
        assertThat(pointTransactionRepository.count()).isEqualTo(1);
    }

}