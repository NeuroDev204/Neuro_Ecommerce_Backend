package com.neuro.repository;

import com.neuro.entity.Notification;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Integer> {
    @Query("""
                SELECT n FROM Notification n
                LEFT JOIN NotificationView v
                  ON v.notification = n AND v.user.userId = :userId
                WHERE (n.recipient.userId = :userId OR n.recipient IS NULL)
                  AND (v.status IS NULL OR v.status <> 'INACTIVE')
                  AND n.createdAt < :now
                ORDER BY n.createdAt DESC
            """)
    List<Notification> findActiveForUser(
            @Param("userId") String userId,
            @Param("now") LocalDateTime now,
            Pageable pageable
    );


}
