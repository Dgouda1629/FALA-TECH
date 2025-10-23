package com.EXAMPLE.TECH.Service;

import com.EXAMPLE.TECH.Entity.Order;
import com.EXAMPLE.TECH.Enum.OrderStatus;
import com.EXAMPLE.TECH.PubSub.OrderPublisher;
import com.EXAMPLE.TECH.Repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderPublisher orderPublisher;

    // Create new order
    public Order createOrder(Order order) {
        String generatedId = generateUniqueOrderId();
        order.setLogisticOrderId(generatedId);
        order.setStatus(OrderStatus.CREATED);

        Order savedOrder = orderRepository.save(order);
        orderPublisher.publishOrderCreated(savedOrder);

        return savedOrder;
    }

    // Cancel order
    public Optional<Order> cancelOrder(String logisticOrderId) {
        Optional<Order> orderOpt = orderRepository.findByLogisticOrderId(logisticOrderId);

        orderOpt.ifPresent(order -> {
            if (order.getStatus() == OrderStatus.DELIVERED) {
                throw new IllegalStateException("Delivered orders cannot be cancelled");
            } else if (order.getStatus() == OrderStatus.CANCELLED) {
                throw new IllegalStateException("Order is already cancelled");
            } else {
                order.setStatus(OrderStatus.CANCELLED);
                orderRepository.save(order);
                orderPublisher.publishOrderCreated(order);
            }
        });

        return orderOpt;
    }

    // Mark order as In Transit
    public Optional<Order> markInTransit(String logisticOrderId) {
        Optional<Order> orderOpt = orderRepository.findByLogisticOrderId(logisticOrderId);

        orderOpt.ifPresent(order -> {
            if (order.getStatus() == OrderStatus.CANCELLED) {
                throw new IllegalStateException("Cancelled orders cannot be set In Transit");
            } else if (order.getStatus() == OrderStatus.DELIVERED) {
                throw new IllegalStateException("Delivered orders cannot be set In Transit");
            } else if (order.getStatus() == OrderStatus.IN_TRANSIT) {
                throw new IllegalStateException("Order is already In Transit");
            } else {
                order.setStatus(OrderStatus.IN_TRANSIT);
                orderRepository.save(order);
                orderPublisher.publishOrderCreated(order);
            }
        });

        return orderOpt;
    }

    // Mark order as Delivered
    public Optional<Order> markDelivered(String logisticOrderId) {
        Optional<Order> orderOpt = orderRepository.findByLogisticOrderId(logisticOrderId);

        orderOpt.ifPresent(order -> {
            if (order.getStatus() == OrderStatus.CANCELLED) {
                throw new IllegalStateException("Cancelled orders cannot be delivered");
            } else if (order.getStatus() == OrderStatus.DELIVERED) {
                throw new IllegalStateException("Order is already delivered");
            } else if (order.getStatus() != OrderStatus.IN_TRANSIT) {
                throw new IllegalStateException("Only orders In Transit can be delivered");
            } else {
                order.setStatus(OrderStatus.DELIVERED);
                orderRepository.save(order);
                orderPublisher.publishOrderCreated(order);
            }
        });

        return orderOpt;
    }

    // Get all orders
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    // Generate unique order ID
    private String generateUniqueOrderId() {
        int randomNum = ThreadLocalRandom.current().nextInt(1000, 9999);
        long timestamp = System.currentTimeMillis() % 10000;
        return "ORDER-" + randomNum + timestamp;
    }
}
