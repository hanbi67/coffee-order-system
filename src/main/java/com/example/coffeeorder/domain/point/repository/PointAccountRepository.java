package com.example.coffeeorder.domain.point.repository;

import com.example.coffeeorder.domain.point.entity.PointAccount;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PointAccountRepository extends JpaRepository<PointAccount,Long> {
}
