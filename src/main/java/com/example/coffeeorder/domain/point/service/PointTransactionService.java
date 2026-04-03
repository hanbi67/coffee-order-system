package com.example.coffeeorder.domain.point.service;

import com.example.coffeeorder.common.exception.ErrorEnum;
import com.example.coffeeorder.common.exception.ServiceException;
import com.example.coffeeorder.domain.point.dto.ChargePointRequest;
import com.example.coffeeorder.domain.point.dto.ChargePointResponse;
import com.example.coffeeorder.domain.point.entity.PointAccount;
import com.example.coffeeorder.domain.point.entity.PointTransaction;
import com.example.coffeeorder.domain.point.repository.PointAccountRepository;
import com.example.coffeeorder.domain.point.repository.PointTransactionRepository;
import com.example.coffeeorder.domain.user.entity.User;
import com.example.coffeeorder.domain.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class PointTransactionService {
    private final UserRepository userRepository;
    private final PointAccountRepository pointAccountRepository;
    private final PointTransactionRepository pointTransactionRepository;

    /**
     * 포인트 충전 - 낙관적 락 적용으로 인한 트랜잭션 분리
     */
    @Transactional
    public ChargePointResponse charge(ChargePointRequest request) {
        // 유저 조회
        User user = userRepository.findByUserKey(request.getUserKey()).orElseThrow(
                () -> new ServiceException(ErrorEnum.ERR_USER_NOT_FOUND));

        // 포인트 계좌 조회
        PointAccount pointAccount = pointAccountRepository.findByUserId(user.getId()).orElseThrow(
                () -> new ServiceException(ErrorEnum.ERR_POINT_ACCOUNT_NOT_FOUND));

        // 포인트 충전
        pointAccount.charge(request.getAmount());

        // 충전 이력 기록
        PointTransaction transaction = PointTransaction.charge(
                pointAccount.getId(),
                request.getAmount()
        );
        pointTransactionRepository.save(transaction);

        log.info("[PointCharge] userKey={}, amount={}, balance={}",
                request.getUserKey(), request.getAmount(), pointAccount.getBalance());

        return ChargePointResponse.of(request.getUserKey(), pointAccount, request.getAmount());
    }
}
