package com.neuro.entity;

import com.neuro.enums.NotificationViewStatus;
import com.neuro.enums.SexStatus;
import com.neuro.enums.UserStatus;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "users")
//@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
@Getter
@Setter
public class User {
    @Id
    @Column(name = "user_id")
    @GeneratedValue(strategy = GenerationType.UUID)
    String userId;
    @Column(
            name = "username",
            columnDefinition = "VARCHAR(255) COLLATE utf8mb4_unicode_ci"
    ) // không phân biệt chữ hoa thường
    String userName;
    @Email
    @Column(
            name = "email",
            columnDefinition = "VARCHAR(255) COLLATE utf8mb4_unicode_ci"
    )
    String email;
    @Column(
            name = "email_verified",
            nullable = false,
            columnDefinition = "boolean default false"
    )
    boolean emailVerified;

    @Column(
            name = "password",
            nullable = true
    )
    String password;

    @Column(name = "image_url", nullable = true)
    String imageUrl;

    @Column(name = "name", nullable = false)
    String name;

    @Column(name = "sex", nullable = true)
    @Enumerated(EnumType.STRING)
    SexStatus sex;

    @Column(name = "birthday", nullable = true)
    LocalDateTime birthday;

    @Column(name = "phone_number")
    String phoneNumber;

    @Column(name = "avatar_url")
    String avatarUrl;

    // Id cua google khi dang nhap bang google
    @Column(name = "google_id", nullable = true)
    String googleId;

    @Column(name = "user_status", nullable = false)
    @Enumerated(EnumType.STRING)
    UserStatus userStatus;


    @ManyToOne
    @JoinColumn(name = "role_id", nullable = false)
    private Role role;

    LocalDateTime createdAt;
    LocalDateTime updatedAt;

    @OneToMany(mappedBy = "user",cascade = {
            CascadeType.PERSIST,
            CascadeType.MERGE,
            CascadeType.REFRESH,
            CascadeType.DETACH
    }, fetch = FetchType.LAZY)
    @JsonManagedReference(value = "user-addresses")
    Set<Address> addresses = new HashSet<>();

//    @OneToMany (mappedBy = "user", cascade = {
//            CascadeType.PERSIST,
//            CascadeType.MERGE,
//            CascadeType.REFRESH,
//            CascadeType.DETACH
//    }, fetch = FetchType.LAZY)
//    @JsonManagedReference(value = "user-emailVerificationCodes")
//
//    Set<EmailVerificationCode> emailVerificationCodes = new HashSet<>();


    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL)
    @JsonBackReference
    EmailVerificationCode emailVerificationCode;

    @OneToMany(mappedBy = "user", cascade = {
            CascadeType.PERSIST,
            CascadeType.MERGE,
            CascadeType.REFRESH,
            CascadeType.DETACH
    }, fetch = FetchType.LAZY)
    @JsonManagedReference(value = "user-orders")

    Set<Order> orders = new HashSet<>();

    @OneToMany(mappedBy = "author", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference(value = "user-blogs")

    Set<Blog> blogs = new HashSet<>();

    @OneToMany(mappedBy = "user")
    @JsonManagedReference(value = "user-cartItems")
    Set<Cart_Items> cartItems;

    @OneToMany(mappedBy = "recipient", cascade ={
            CascadeType.MERGE,
            CascadeType.PERSIST,
            CascadeType.REFRESH,
            CascadeType.DETACH
    },  fetch = FetchType.LAZY)
    @JsonManagedReference
    private Set<Notification> notifications;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference(value = "user-wishlists")
    Set<Wishlist> wishlists = new HashSet<>();
}
