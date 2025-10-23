package com.EXAMPLE.TECH.Controller;

import com.EXAMPLE.TECH.Entity.Order;
import com.EXAMPLE.TECH.Service.OrderService;
import com.EXAMPLE.TECH.PubSub.OrderPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderContrller {

    private final OrderService orderService;
    private final OrderPublisher orderPublisher; // Add Publisher

    // Create new order
    @PostMapping
    public ResponseEntity<Order> addOrder(@RequestBody Order order) {
        // Generate logisticOrderId if not provided
        if (order.getLogisticOrderId() == null || order.getLogisticOrderId().isEmpty()) {
            order.setLogisticOrderId("ORD-" + UUID.randomUUID().toString().substring(0, 8));
        }

        // Save to DB via service
        Order savedOrder = orderService.createOrder(order);

        // Publish ORDER_CREATED event to GCP Pub/Sub
        orderPublisher.publishOrderCreated(savedOrder);

        return ResponseEntity.ok(savedOrder);
    }

    // Cancel order
    @PutMapping("/{logisticOrderId}/cancel")
    public ResponseEntity<?> cancelOrder(@PathVariable String logisticOrderId) {
        try {
            Order updatedOrder = orderService.cancelOrder(logisticOrderId)
                    .orElseThrow(() -> new RuntimeException("Order not found"));
            return ResponseEntity.ok(updatedOrder);
        } catch (IllegalStateException e) {
            return buildErrorResponse(e.getMessage());
        }
    }

    // Mark In Transit
    @PutMapping("/{logisticOrderId}/in-transit")
    public ResponseEntity<?> markInTransit(@PathVariable String logisticOrderId) {
        try {
            Order updatedOrder = orderService.markInTransit(logisticOrderId)
                    .orElseThrow(() -> new RuntimeException("Order not found"));
            return ResponseEntity.ok(updatedOrder);
        } catch (IllegalStateException e) {
            return buildErrorResponse(e.getMessage());
        }
    }

    // Mark Delivered
    @PutMapping("/{logisticOrderId}/delivered")
    public ResponseEntity<?> markDelivered(@PathVariable String logisticOrderId) {
        try {
            Order updatedOrder = orderService.markDelivered(logisticOrderId)
                    .orElseThrow(() -> new RuntimeException("Order not found"));
            return ResponseEntity.ok(updatedOrder);
        } catch (IllegalStateException e) {
            return buildErrorResponse(e.getMessage());
        }
    }

    // Get all orders
    @GetMapping
    public ResponseEntity<List<Order>> getAllOrders() {
        return ResponseEntity.ok(orderService.getAllOrders());
    }

    // Helper method to return JSON error message
    private ResponseEntity<Map<String, String>> buildErrorResponse(String message) {
        Map<String, String> error = new HashMap<>();
        error.put("message", message);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }
}
