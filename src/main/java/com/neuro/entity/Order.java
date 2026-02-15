package com.neuro.entity;

import com.neuro.enums.OrderStatus;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "orders")
//@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    String orderId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonBackReference(value = "user-orders")

    User user;
    @OneToOne
    @JoinColumn(name = "shipping_address_id", nullable = false)
    Address shippingAddress;
    @Column(name = "total_amount", nullable = false)
    Double totalAmount;
    @Column(name = "order_status",nullable = false)
    @Enumerated(EnumType.STRING)
    OrderStatus orderStatus;

   @OneToOne
    @JoinColumn(name = "payment_id", nullable = false)
   @JsonManagedReference(value = "order-payment")
   Payment payment;

    @Column(name = "created_at", nullable = false, updatable = false)
    LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    LocalDateTime updatedAt;


    @OneToMany (mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference(value = "order-orderDetails")
    Set<OrderDetails> orderDetails = new HashSet<>();

}
