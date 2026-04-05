package com.example.coffeeorder.domain.order.event;

import com.example.coffeeorder.domain.menu.entity.Menu;
import com.example.coffeeorder.domain.menu.enums.MenuCategory;
import com.example.coffeeorder.domain.menu.repository.MenuRepository;
import com.example.coffeeorder.domain.order.client.DataPlatformClient;
import com.example.coffeeorder.domain.order.dto.CreateOrderRequest;
import com.example.coffeeorder.domain.order.repository.OrderRepository;
import com.example.coffeeorder.domain.order.service.OrderService;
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
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@SpringBootTest
class DataPlatformEventTest {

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

    @MockitoBean
    private DataPlatformClient dataPlatformClient;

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
                Menu.create("아메리카노", "에스프레소", MENU_PRICE, MenuCategory.COFFEE)
        );

        PointAccount account = PointAccount.create(savedUser.getId());
        account.charge(INITIAL_BALANCE);
        pointAccountRepository.save(account);
    }

    @Test
    @DisplayName("주문 성공 시 데이터 플랫폼에 사용자 식별값, 메뉴ID, 결제금액 전송")
    void order_success_data_platform_called() throws InterruptedException {
        // given
        CreateOrderRequest request = new CreateOrderRequest("test_user", savedMenu.getId());

        // when
        orderService.createOrder(request);

        Thread.sleep(500);

        // then - 사용자 식별값, 메뉴ID, 결제금액이 정확히 전송됐는지 검증
        verify(dataPlatformClient, times(1)).send(
                eq("test_user"),    // 사용자 식별값
                eq(savedMenu.getId()),   // 메뉴 ID
                eq(MENU_PRICE)           // 결제 금액
        );
    }

    @Test
    @DisplayName("주문 실패 시 데이터 플랫폼에 미전송")
    void order_fail_data_platform_not_called() throws InterruptedException {
        // given
        Menu expensiveMenu = menuRepository.save(
                Menu.create("초고가 커피", "아주 비싸다", INITIAL_BALANCE + 1000, MenuCategory.COFFEE)
        );
        CreateOrderRequest request = new CreateOrderRequest("test_user", expensiveMenu.getId());

        // when - 주문 실패
        try {
            orderService.createOrder(request);
        } catch (Exception ignored) {}

        Thread.sleep(500);

        // then - 트랜잭션 롤백 시 AFTER_COMMIT 이벤트 미발행으로 전송 안 됨
        verify(dataPlatformClient, never()).send(any(), any(), anyInt());
    }
}
