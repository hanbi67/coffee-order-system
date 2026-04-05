package com.example.coffeeorder.domain.user.service;

import com.example.coffeeorder.common.exception.ErrorEnum;
import com.example.coffeeorder.common.exception.ServiceException;
import com.example.coffeeorder.domain.point.repository.PointAccountRepository;
import com.example.coffeeorder.domain.user.dto.CreateUserRequest;
import com.example.coffeeorder.domain.user.dto.CreateUserResponse;
import com.example.coffeeorder.domain.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class UserServiceTest {

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PointAccountRepository pointAccountRepository;

    @BeforeEach
    void setUp() {
        pointAccountRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    @DisplayName("유저 생성 성공 - 유저 생성 시 포인트 계좌 자동 생성")
    void createUser_success_point_account_created() {
        // given
        CreateUserRequest request = new CreateUserRequest("user_001");

        // when
        userService.createUser(request);

        // then
        assertThat(pointAccountRepository.count()).isEqualTo(1);
    }

    @Test
    @DisplayName("유저 생성 실패 - 중복 userKey면 예외 발생")
    void createUser_fail_duplicate_user_key() {
        // given
        CreateUserRequest request = new CreateUserRequest("user_001");
        userService.createUser(request);

        // when & then
        assertThatThrownBy(() -> userService.createUser(request))
                .isInstanceOf(ServiceException.class)
                .satisfies(e -> assertThat(((ServiceException) e).getErrorEnum())
                        .isEqualTo(ErrorEnum.ERR_USER_DUPLICATE_KEY));
    }

}