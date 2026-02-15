package com.neuro.entity;

import com.neuro.enums.PaymentStatus;
import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Entity
@Table(name = "payments")
//@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    String orderId;

    @Column(name = "payment_method", nullable = false, columnDefinition = "VARCHAR(50) COLLATE utf8mb4_unicode_ci")
    String paymentMethod;
    @Column(name = "amount", nullable = false)
    Double amount;
    @Column(name = "currency", nullable = false, columnDefinition = "VARCHAR(10) COLLATE utf8mb4_unicode_ci")
    String currency;
    @Column(name = "status", nullable = false, columnDefinition = "VARCHAR(20) COLLATE utf8mb4_unicode_ci")
            @Enumerated(EnumType.STRING)
    PaymentStatus status;

    String transactionId;
    @OneToOne
    @JoinColumn(name = "order_id", nullable = false)
    @JsonBackReference(value = "order-payment")

    Order order;
}
