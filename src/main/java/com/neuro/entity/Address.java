package com.neuro.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;



@Entity
@Table(name = "addresses")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
public class Address {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Integer addressId;

    @Column(name = "address_line_1", nullable = false, columnDefinition = "VARCHAR(255) COLLATE utf8mb4_unicode_ci")
    String addressLine1;
    @Column(name = "address_line_2", columnDefinition = "VARCHAR(255) COLLATE utf8mb4_unicode_ci")
    String addressLine2;
    @Column(name = "province", nullable = false, columnDefinition = "VARCHAR(255) COLLATE utf8mb4_unicode_ci")
    String province;
    @Column(name = "district", nullable = false, columnDefinition = "VARCHAR(255) COLLATE utf8mb4_unicode_ci")
    String district;
    @Column(name = "ward", nullable = false, columnDefinition = "VARCHAR(255) COLLATE utf8mb4_unicode_ci")
    String ward;

    @Column(name = "is_default", nullable = false, columnDefinition = "boolean default false")
    boolean isDefault;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    @JsonBackReference(value = "user-addresses")
    User user;

    @Column(name = "is_deleted", nullable = false, columnDefinition = "boolean default false")
    boolean isDeleted;
}
