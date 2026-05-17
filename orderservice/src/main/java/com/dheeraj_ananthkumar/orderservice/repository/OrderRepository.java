package com.dheeraj_ananthkumar.orderservice.repository;

import com.dheeraj_ananthkumar.orderservice.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
}
