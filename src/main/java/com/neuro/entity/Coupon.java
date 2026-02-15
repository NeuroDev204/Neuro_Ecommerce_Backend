package com.neuro.entity;

import com.neuro.enums.DiscountType;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Entity
@Table(name = "coupons")
@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
public class Coupon {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Integer couponId;
    @Column(name = "coupon_code", nullable = false, unique = true)
    String couponCode;
    @Column(name = "discount_type")
    @Enumerated(EnumType.STRING)
    DiscountType discountType;
    @Column(name = "discount_value", nullable = false)
    Double discountValue;
    @Column(name = "minimum_order_value", nullable = false)
    Double minimumOrderValue;
    @Column(name = "maximum_discount_value")
    Double maximumDiscountValue;
    @Column(name = "start_date", nullable = false)
    LocalDateTime startDate;
    @Column(name = "end_date", nullable = false)
    LocalDateTime endDate;
    @Column(name = "is_active", nullable = false)
    Boolean isActive;
    @Column(name = "usage_limit")
    Integer usageLimit;
    @Column(name = "used_count", nullable = false)
    Integer usedCount;
    @Column(name = "description")
    String description;
    @Column(name = "created_at", nullable = false, updatable = false)
    LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    LocalDateTime updatedAt;
}
