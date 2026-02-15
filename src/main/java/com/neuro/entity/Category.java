package com.neuro.entity;

import com.neuro.enums.CategoryStatus;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "categories")
@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
public class Category {
    @Id
    @Column(name = "category_id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Integer categoryId;
    @Column(name = "category_name", nullable = false, unique = true, columnDefinition = "VARCHAR(255) COLLATE utf8mb4_unicode_ci")
    String categoryName;
    @Column(name = "slug")
    String slug; // url
    @Column(name = "status" ,nullable = false)
    @Enumerated(EnumType.STRING)
    CategoryStatus categoryStatus;
    @Column(name = "description", columnDefinition = "TEXT COLLATE utf8mb4_unicode_ci")
    String description;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, mappedBy = "category")
    @JsonIgnore

    Set<Product> products = new HashSet<>();
}
