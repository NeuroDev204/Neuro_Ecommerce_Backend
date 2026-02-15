package com.neuro.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "products")
@Getter
@Setter

@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "product_id", nullable = false, unique = true, columnDefinition = "VARCHAR(36) COLLATE utf8mb4_unicode_ci")
    String productId;

    @Column(name = "product_name", nullable = false, columnDefinition = "VARCHAR(255) COLLATE utf8mb4_unicode_ci")
    String productName;

    @Column(name = "description", columnDefinition = "TEXT COLLATE utf8mb4_unicode_ci")
    String description;
    @Column(name = "price", nullable = false)
    Double price;
    @Column(name = "quantity", nullable = false)
    Integer quantity;
    @Column (name="status", nullable=false)
    String status;
    @Column (name="slug", nullable=false, unique=true, columnDefinition = "VARCHAR(255) COLLATE utf8mb4_unicode_ci" )
    String slug;

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference(value = "product-productImages")
    List<ProductImage> productImages = new ArrayList<>();

    @Column(name = "expiration_date")
    String expirationDate;

    LocalDateTime createdAt;
    LocalDateTime updatedAt;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    @JsonBackReference(value = "category-products")

    Category category;

    @ManyToOne
    @JoinColumn(name = "brand_id", nullable = false)
    Brand brand;

//    @OneToMany(cascade = {
//                    CascadeType.MERGE,
//                    CascadeType.PERSIST,
//                    CascadeType.REFRESH,
//                    CascadeType.DETACH
//            },
//            fetch = FetchType.LAZY, mappedBy = "product")
//    Set<Classification> classifications = new HashSet<>();

    @OneToMany(mappedBy = "product", fetch = FetchType.LAZY)
    @JsonManagedReference(value = "product-orderDetails")
    Set<OrderDetails> orderDetails;


// san pham cha của sản phẩm phân loại
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id ", nullable = true, referencedColumnName = "product_id")
    @JsonBackReference
     Product parentProduct;

// list sản phẩm phân loại
    @OneToMany(mappedBy = "parentProduct", cascade ={
            CascadeType.MERGE,
            CascadeType.PERSIST,
            CascadeType.REFRESH,
            CascadeType.DETACH
    },  fetch = FetchType.LAZY)
    @JsonManagedReference
    Set<Product> productOptions;

//    list comment cua san pham

@OneToMany(mappedBy = "product")
@JsonManagedReference("product-rating")
private Set<Rating> ratings;


    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference(value = "product-wishlists")
    Set<Wishlist> wishlists = new HashSet<>();

}
