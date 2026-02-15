package com.neuro.entity;


import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Entity
@Table(name = "flash_sale_products")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
public class FlashSaleProduct {

    @Id
    @Column(name = "flash_sale_product_id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Integer flashSaleProductId;

    @Column(name = "quantity_limit", nullable = true)
    Integer quantityLimit;

    @Column(name = "sold_count")
    int soldCount;

    @Column(name = "discount_percent", nullable = false)
    Double discountPercent;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "flash_sale_id", nullable = false,  referencedColumnName = "flash_sale_id")
    @JsonBackReference
    FlashSale flashSale;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false,  referencedColumnName = "product_id")
    Product product;


}
