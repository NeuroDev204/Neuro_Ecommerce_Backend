package com.neuro.repository;

import com.neuro.entity.Notification;
import com.neuro.entity.NotificationView;
import com.neuro.entity.User;
import com.neuro.enums.NotificationViewStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface NotificationViewRepository extends JpaRepository<NotificationView, Integer> {
    Page<NotificationView> findByUser(User user, Pageable pageable);

    Page<NotificationView> findByUserAndStatus(User user, NotificationViewStatus status, Pageable pageable);

    Optional<NotificationView> findByNotificationAndUser(Notification notification, User user);

    void deleteByNotificationAndUser(Notification notification, User user);

    @Query("""
            SELECT v.notification
            FROM NotificationView v
            WHERE v.user.userId = :userId
              AND v.status = 'ACTIVE'
              AND v.notification.createdAt < :before
            ORDER BY v.notification.createdAt DESC
            """)
    List<Notification> findOlderThan(
            @Param("userId") String userId,
            @Param("before") LocalDateTime before,
            Pageable pageable
    );

}
