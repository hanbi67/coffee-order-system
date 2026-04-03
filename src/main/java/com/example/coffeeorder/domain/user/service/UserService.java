package com.example.coffeeorder.domain.user.service;

import com.example.coffeeorder.common.exception.ErrorEnum;
import com.example.coffeeorder.common.exception.ServiceException;
import com.example.coffeeorder.domain.point.entity.PointAccount;
import com.example.coffeeorder.domain.point.repository.PointAccountRepository;
import com.example.coffeeorder.domain.user.dto.CreateUserRequest;
import com.example.coffeeorder.domain.user.dto.CreateUserResponse;
import com.example.coffeeorder.domain.user.entity.User;
import com.example.coffeeorder.domain.user.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PointAccountRepository pointAccountRepository;

    /**
     * 유저 생성
     * - userKey 중복 시 ERR_USER_DUPLICATE_KEY 발생
     */
    @Transactional
    public CreateUserResponse createUser(CreateUserRequest request) {
        if (userRepository.existsByUserKey(request.getUserKey())) {
            throw new ServiceException(ErrorEnum.ERR_USER_DUPLICATE_KEY);
        }

        User user = User.create(request.getUserKey());
        userRepository.save(user);

        // 유저 생성 시 포인트 계좌 자동 생성
        PointAccount pointAccount = PointAccount.create(user.getId());
        pointAccountRepository.save(pointAccount);

        return CreateUserResponse.from(user);
    }
}
