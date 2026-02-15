package com.neuro.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "wishlists")
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Wishlist {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "wishlist_id")
    String wishlistId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonBackReference(value = "user-wishlists")
    User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    @JsonBackReference(value = "product-wishlists")
    Product product;

    @Column(name = "created_at", nullable = false)
    LocalDateTime createdAt;


    @Column(
            name = "move_to_cart",
            nullable = false,
            columnDefinition = "BOOLEAN DEFAULT FALSE"
    )

    boolean moveToCart;


    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
    }
}
