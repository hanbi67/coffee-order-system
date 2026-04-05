package com.example.coffeeorder.domain.point.service;

import com.example.coffeeorder.common.exception.ErrorEnum;
import com.example.coffeeorder.common.exception.ServiceException;
import com.example.coffeeorder.domain.point.dto.ChargePointRequest;
import com.example.coffeeorder.domain.point.dto.ChargePointResponse;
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

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;

@SpringBootTest
class PointServiceTest {

    @Autowired
    private PointService pointService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PointAccountRepository pointAccountRepository;

    @Autowired
    private PointTransactionRepository pointTransactionRepository;

    private User savedUser;
    private PointAccount savedAccount;

    @BeforeEach
    void setUp() {
        pointTransactionRepository.deleteAll();
        pointAccountRepository.deleteAll();
        userRepository.deleteAll();

        savedUser = userRepository.save(User.create("test_user"));
        savedAccount = pointAccountRepository.save(PointAccount.create(savedUser.getId()));
    }

    @Test
    @DisplayName("동시성 테스트 - 동일 유저에게 동시에 5번 충전 요청 시 모든 충전이 정상 반영")
    void charge_concurrency_all_success() throws InterruptedException {
        // given
        int threadCount = 5;
        int chargeAmount = 1000;
        ExecutorService executorService = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failCount = new AtomicInteger(0);

        // when - 5개 스레드가 동시에 1000원씩 충전
        for (int i = 0; i < threadCount; i++) {
            executorService.submit(() -> {
                try {
                    pointService.charge(new ChargePointRequest("test_user", chargeAmount));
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

        // then - 모든 충전이 성공해야 함
        PointAccount result = pointAccountRepository.findByUserId(savedUser.getId()).orElseThrow();
        assertThat(successCount.get()).isEqualTo(threadCount);
        assertThat(failCount.get()).isEqualTo(0);
        assertThat(result.getBalance()).isEqualTo(chargeAmount * threadCount); // 5000원
    }

    @Test
    @DisplayName("동시성 테스트 - 서로 다른 금액을 동시에 충전해도 총액이 정확히 반영")
    void charge_concurrency_no_money_loss() throws InterruptedException {
        // given
        int[] amounts = {5000, 3000, 2000, 4000, 1000};
        int expectedTotal = 5000 + 3000 + 2000 + 4000 + 1000; // 15000원
        ExecutorService executorService = Executors.newFixedThreadPool(amounts.length);
        CountDownLatch latch = new CountDownLatch(amounts.length);

        // when
        for (int amount : amounts) {
            executorService.submit(() -> {
                try {
                    pointService.charge(new ChargePointRequest("test_user", amount));
                } finally {
                    latch.countDown();
                }
            });
        }
        latch.await();
        executorService.shutdown();

        // then - 어떤 금액도 유실되지 않고 총합이 정확해야 함
        PointAccount result = pointAccountRepository.findByUserId(savedUser.getId()).orElseThrow();
        assertThat(result.getBalance()).isEqualTo(expectedTotal);

        // 이력 건수와 충전 횟수가 일치해야함
        assertThat(pointTransactionRepository.count()).isEqualTo(amounts.length);
    }

    @Test
    @DisplayName("동시성 테스트 - 동시 충전 시 이력이 정확히 충전 횟수만큼 기록된다")
    void charge_concurrency_transaction_count() throws InterruptedException {
        // given
        int threadCount = 5;
        ExecutorService executorService = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);

        // when
        for (int i = 0; i < threadCount; i++) {
            executorService.submit(() -> {
                try {
                    pointService.charge(new ChargePointRequest("test_user", 1000));
                } finally {
                    latch.countDown();
                }
            });
        }
        latch.await();
        executorService.shutdown();

        // then - 이력도 정확히 5건 기록되어야 함
        assertThat(pointTransactionRepository.count()).isEqualTo(threadCount);
    }

    @Test
    @DisplayName("포인트 충전 성공 - 잔액이 충전 금액만큼 증가")
    void charge_success() {
        // given
        ChargePointRequest request = new ChargePointRequest("test_user", 10000);

        // when
        ChargePointResponse response = pointService.charge(request);

        // then
        assertThat(response.getBalance()).isEqualTo(10000);
        assertThat(response.getCharged()).isEqualTo(10000);
        assertThat(response.getUserKey()).isEqualTo("test_user");
    }

    @Test
    @DisplayName("포인트 충전 성공 - 충전 이력 기록")
    void charge_success_transaction_logged() {
        // given
        ChargePointRequest request = new ChargePointRequest("test_user", 5000);

        // when
        pointService.charge(request);

        // then
        assertThat(pointTransactionRepository.count()).isEqualTo(1);
    }

}