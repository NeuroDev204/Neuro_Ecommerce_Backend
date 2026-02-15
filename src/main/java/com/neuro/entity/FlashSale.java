package com.neuro.entity;


import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;
import java.util.Set;

@Entity
@Table(name = "flash_sales")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
public class FlashSale {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "flash_sale_id", nullable = false, columnDefinition = "VARCHAR(36) COLLATE utf8mb4_unicode_ci")
    String flashSaleId;

    @Column(name = "flash_sale_name", nullable = false)
    String flashSaleName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false,  referencedColumnName = "user_id")
    User user;

    @Column(name = "start_date", nullable = false)
    LocalDateTime startDate;

    @Column(name = "end_date", nullable = false)
    LocalDateTime endDate;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, mappedBy = "flashSale")
    Set<FlashSaleProduct> flashSaleProducts;


}
