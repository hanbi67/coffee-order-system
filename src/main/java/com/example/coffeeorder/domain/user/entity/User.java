package com.example.coffeeorder.domain.user.entity;

import com.example.coffeeorder.common.entity.Base;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "users")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User extends Base {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_key", nullable = false, unique = true, length = 100)
    private String userKey;

    private User(String userKey) {
        this.userKey = userKey;
    }

    public static User create(String userKey) {
        return new User(userKey);
    }
}
