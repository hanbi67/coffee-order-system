package com.example.coffeeorder.domain.menu.entity;

import com.example.coffeeorder.common.entity.Base;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "menus")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Menu extends Base {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, unique = true, length = 100)
    private String name;

    @Column(name = "description", nullable = false)
    private String description;

    @Column(name = "price", nullable = false)
    private int price;

    @Column(name = "is_available", nullable = false)
    private boolean isAvailable;

    private Menu(String name, String description, int price) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.isAvailable = true;
    }

    public static Menu create(String name, String description, int price) {
        return new Menu(name, description, price);
    }

}
