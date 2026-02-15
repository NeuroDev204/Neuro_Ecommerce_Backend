package com.neuro.entity;


import com.neuro.enums.NotificationViewStatus;
import com.neuro.enums.OrderStatus;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;


@Entity
@Table(name = "notification_views")
@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
public class NotificationView {

    @Id
    @Column(name = "notification_view_id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Integer notificationViewId;

    @Column(name = "viewed_at", nullable = false)
    LocalDateTime viewedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "notification_id", nullable = false, referencedColumnName = "notification_id")
    Notification notification;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, referencedColumnName = "user_id")
    User user;

    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    NotificationViewStatus status;

    @PrePersist
    protected void onCreate() {
        viewedAt = LocalDateTime.now();
    }


}
