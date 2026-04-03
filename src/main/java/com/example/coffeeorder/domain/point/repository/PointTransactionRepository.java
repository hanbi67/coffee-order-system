package com.example.coffeeorder.domain.point.repository;

import com.example.coffeeorder.domain.point.entity.PointTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PointTransactionRepository extends JpaRepository<PointTransaction, Long> {
}
