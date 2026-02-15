package com.neuro.service;

import com.neuro.dto.response.notification.NotificationResponse;
import com.neuro.entity.Notification;
import com.neuro.entity.NotificationView;
import com.neuro.entity.User;
import com.neuro.enums.NotificationViewStatus;
import com.neuro.exception.AppException;
import com.neuro.exception.UserErrorCode;
import com.neuro.mapper.NotificationMapper;
import com.neuro.repository.NotificationRepository;
import com.neuro.repository.NotificationViewRepository;
import com.neuro.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class NotificationViewService {

    NotificationRepository notificationRepository;
    NotificationViewRepository notificationViewRepository;
    UserRepository userRepository;
    NotificationMapper notificationMapper;
    // Lấy danh sách thông báo của user


//    public NotificationCursorPage getUserNotifications(LocalDateTime before, Integer lastId, Integer limit) {
//        var context = SecurityContextHolder.getContext();
//        String userId = context.getAuthentication().getName();
//        User user = userRepository.findById(userId)
//                .orElseThrow(() -> new AppException(UserErrorCode.USER_NOT_EXISTED));
//
//        if (limit == null || limit <= 0) limit = 10;
//        // giới hạn max để tránh abuse
//        if (limit > 100) limit = 100;
//
//        if (before == null) before = LocalDateTime.now();
//
//        // Lấy limit + 1 để kiểm tra xem còn dữ liệu tiếp hay không
//        Pageable pageable = PageRequest.of(0, limit + 1);
//
//        // Lấy từ NotificationView (chỉ ACTIVE views)
//        List<Notification> fetched = notificationViewRepository.findActiveNotificationsBefore(userId, before, lastId, pageable);
//
//        boolean hasMore = fetched.size() > limit;
//        List<Notification> page = hasMore ? fetched.subList(0, limit) : fetched;
//
//        List<NotificationResponse> responses = page.stream()
//                .map(n -> {
//                    NotificationView view = notificationViewRepository
//                            .findByNotificationAndUser(n, user)
//                            .orElseGet(() -> notificationViewRepository.save(
//                                    NotificationView.builder()
//                                            .notification(n)
//                                            .user(user)
//                                            .status(NotificationViewStatus.UNREAD)
//                                            .build()
//                            ));
//
//                    return NotificationResponse.builder()
//                            .notificationId(n.getNotificationId())
//                            .title(n.getTitle())
//                            .message(n.getMessage())
//                            .imageUrl(n.getImageUrl())
//                            .createdAt(n.getCreatedAt())
//                            .senderId(n.getSender() != null ? n.getSender().getUserId() : null)
//                            .recipientId(n.getRecipient() != null ? n.getRecipient().getUserId() : user.getUserId())
//                            .viewed(view.getStatus() == NotificationViewStatus.READ)
//                            .build();
//                })
//                .collect(Collectors.toList());
//
//        LocalDateTime nextBefore = null;
//        Integer nextLastId = null;
//        if (!page.isEmpty()) {
//            Notification last = page.get(page.size() - 1);
//            nextBefore = last.getCreatedAt();
//            nextLastId = last.getNotificationId();
//        }
//
//        return new NotificationCursorPage(responses, hasMore, nextBefore, nextLastId);
//    }

    public List<NotificationResponse> getUserNotifications() {
        var context = SecurityContextHolder.getContext();
        String userId = context.getAuthentication().getName();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(UserErrorCode.USER_NOT_EXISTED));

        LocalDateTime now = LocalDateTime.now();
        Pageable pageable = PageRequest.of(0, 10);

        List<Notification> notifications =
                notificationViewRepository.findOlderThan(userId, now, pageable);

        return notifications.stream()
                .map(n -> {
                    NotificationView view = notificationViewRepository
                            .findByNotificationAndUser(n, user)
                            .orElseGet(() -> notificationViewRepository.save(
                                    NotificationView.builder()
                                            .notification(n)
                                            .user(user)
                                            .status(NotificationViewStatus.UNREAD)
                                            .build()
                            ));

                    // ✅ Chỉ hiển thị nếu không bị UNACTIVE
                    if (view.getStatus() == NotificationViewStatus.INACTIVE) {
                        return null;
                    }

                    NotificationResponse resp = notificationMapper.toResponse(n);
                    resp.setViewed(view.getStatus() == NotificationViewStatus.READ);
                    return resp;
                })
                .filter(Objects::nonNull)
                .toList();
    }



//    public List<NotificationResponse> getUserNotifications(String userId, LocalDateTime before) {
//        if (before == null) before = LocalDateTime.now();
//        Pageable pageable = PageRequest.of(0, 10);
//
//        List<Notification> notifications = notificationViewRepository
//                .findOlderThan(userId, before, pageable);
//
//        return notifications.stream()
//                .map(n -> notificationMapper.toResponse(n))
//                .toList();
//    }



    // Mark as read
    public void markAsRead(Integer notificationId) {
        var context = SecurityContextHolder.getContext();
        String userId = context.getAuthentication().getName();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(UserErrorCode.USER_NOT_EXISTED));

        Notification notification = notificationRepository.findById(notificationId).orElseThrow();

        NotificationView view = notificationViewRepository
                .findByNotificationAndUser(notification, user)
                .orElseGet(() -> notificationViewRepository.save(
                        NotificationView.builder()
                                .notification(notification)
                                .user(user)
                                .status(NotificationViewStatus.UNREAD)
                                .build()
                ));

        // ✅ Cập nhật trạng thái đọc
        view.setStatus(NotificationViewStatus.READ);
        view.setViewedAt(LocalDateTime.now());
        notificationViewRepository.save(view);
    }



    // Delete
    public void delete(Integer notificationId) {
        var context = SecurityContextHolder.getContext();
        String userId = context.getAuthentication().getName();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(UserErrorCode.USER_NOT_EXISTED));

        Notification notification = notificationRepository.findById(notificationId).orElseThrow();
        notificationViewRepository.deleteByNotificationAndUser(notification, user);
    }
}
