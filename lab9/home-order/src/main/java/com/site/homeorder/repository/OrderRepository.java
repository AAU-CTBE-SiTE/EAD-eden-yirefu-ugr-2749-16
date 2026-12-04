package com.site.homeorder.repository;

import com.site.homeorder.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {

    boolean existsByCustomerId(String customerId);
}