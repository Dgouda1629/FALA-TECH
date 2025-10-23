package com.EXAMPLE.TECH.Repository;

import com.EXAMPLE.TECH.Entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {
    Optional<Order> findByLogisticOrderId(String logisticOrderId);

}
