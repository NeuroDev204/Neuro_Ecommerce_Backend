package com.neuro.entity;

import com.neuro.enums.ShippingStatus;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Entity
@Table(name = "shippings")
@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
public class Shipping {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    String shippingId;
    @Column(name = "carrier", nullable = false, columnDefinition = "VARCHAR(255) COLLATE utf8mb4_unicode_ci")
    String carrier;
    @Column(name = "tracking_number", nullable = false, columnDefinition = "VARCHAR(255) COLLATE utf8mb4_unicode_ci")
    String trackingNumber;
    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    ShippingStatus status;
    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumn(name = "order_id", nullable = false)
    Order order;
    LocalDateTime shippedAt;
    LocalDateTime deliveredAt;
}
