package com.EXAMPLE.TECH.Entity;


import com.EXAMPLE.TECH.Enum.OrderStatus;
import jakarta.persistence.*;
import lombok.*;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Data
@Table(name = "orders")

public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String logisticOrderId;

    @Column(nullable = false)
    private String customerInfo;

    @Column(nullable = false)
    private String destinationInfo;

    @Enumerated(EnumType.STRING)
    private OrderStatus status;


}
