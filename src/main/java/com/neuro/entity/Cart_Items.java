package com.neuro.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "cart_items")
@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
public class Cart_Items {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    String cartItemsId;
    @Column(name = "quantity", nullable = false, columnDefinition = "int default 1")
    Integer quantity;
    @ManyToOne
    @JsonBackReference(value = "user-cartItems")
    @JoinColumn(name = "user_id", nullable = false)
    User user;

    @Column(name = "price")
    Double price;

    @ManyToOne
    @JoinColumn(name = "product_id", nullable = false)
    Product product;

}
