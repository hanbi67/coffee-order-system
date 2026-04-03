package com.example.coffeeorder.domain.user.repository;

import com.example.coffeeorder.domain.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    boolean existsByUserKey(String userKey);

    Optional<User> findByUserKey(String userKey);
}
