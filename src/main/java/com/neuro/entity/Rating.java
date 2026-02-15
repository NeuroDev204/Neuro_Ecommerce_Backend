package com.neuro.entity;


import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;
import java.util.Set;

@Entity
@Table(name = "ratings")
@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
public class Rating {

    @Id
    @Column(name = "rating_id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Integer ratingId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false,  referencedColumnName = "user_id")
    User user;

    @ManyToOne
    @JoinColumn(name = "product_id")
    @JsonBackReference("product-rating")
    private Product product;


    @Column(name = "rating", nullable = false)
    Integer rating;


    @Column(name = "comment",nullable = false, columnDefinition = "TEXT COLLATE utf8mb4_unicode_ci")
    String comment;

    @Column(name = "created_at", nullable = false)
    LocalDateTime createdAt;

    // rating duoc reply
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id ", nullable = true, referencedColumnName = "rating_id")
    @JsonBackReference
    Rating parentRating;



    // list reply rating
    @OneToMany(mappedBy = "parentRating", cascade =CascadeType.ALL,  fetch = FetchType.LAZY)
    @JsonManagedReference
    Set<Rating> ratings;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
