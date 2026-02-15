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
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class NotificationService {

    NotificationRepository notificationRepository;
    NotificationViewRepository notificationViewRepository;
    UserRepository userRepository;
    SimpMessagingTemplate messagingTemplate;
    NotificationMapper notificationMapper;

    // ----------------- SEND -----------------

    // Gửi cho 1 user
    public NotificationResponse sendToUser(String recipientId, String title, String message, String imageUrl) {
        // ✅ Lấy sender tự động từ context
        var context = SecurityContextHolder.getContext();
        String senderId = context.getAuthentication().getName();

        User sender = userRepository.findById(senderId).orElseThrow();
        User recipient = userRepository.findById(recipientId).orElseThrow();

        Notification notification = Notification.builder()
                .sender(sender)
                .recipient(recipient)
                .title(title)
                .message(message)
                .imageUrl(imageUrl)
                .build();
        Notification saved = notificationRepository.save(notification);

        // Tạo view cho recipient
        NotificationView view = NotificationView.builder()
                .notification(saved)
                .user(recipient)
                .status(NotificationViewStatus.UNREAD)
                .build();
        notificationViewRepository.save(view);

        NotificationResponse response = notificationMapper.toResponse(saved);
        response.setViewed(false);

        // Gửi realtime qua socket
        messagingTemplate.convertAndSendToUser(recipientId, "/queue/notifications", response);
        return response;
    }

    // Gửi cho nhiều user
    public List<NotificationResponse> sendToUsers(List<String> recipientIds, String title, String message, String imageUrl) {
        List<NotificationResponse> responses = new ArrayList<>();
        for (String recipientId : recipientIds) {
            responses.add(sendToUser(recipientId, title, message, imageUrl));
        }
        return responses;
    }

    // Broadcast (gửi tất cả)
    public NotificationResponse sendToAll(String title, String message, String imageUrl) {
        // ✅ 1️⃣ Lấy sender từ context
        var context = SecurityContextHolder.getContext();
        String senderId = context.getAuthentication().getName();
        User sender = userRepository.findById(senderId).orElseThrow();

        // ✅ 2️⃣ Tạo notification broadcast
        Notification notification = Notification.builder()
                .sender(sender)
                .recipient(null) // broadcast
                .title(title)
                .message(message)
                .imageUrl(imageUrl)
                .build();

        Notification saved = notificationRepository.save(notification);

        // ✅ 3️⃣ Map sang response để gửi realtime
        NotificationResponse response = notificationMapper.toResponse(saved);
        response.setViewed(false); // mặc định chưa ai xem

        // ✅ 4️⃣ Push realtime tới tất cả user đang subscribe
        // Ai đang kết nối tới "/topic/notifications" sẽ nhận được thông báo này
        messagingTemplate.convertAndSend("/topic/notifications", response);

        // ✅ 5️⃣ Không tạo NotificationView ở đây — sẽ tạo khi user load danh sách
        // (lazy creation nằm trong NotificationViewService.getUserNotifications())

        return response;
    }

    // ----------------- READ / QUERY -----------------

    // Lấy danh sách notification của user (lazy creation views)
    public List<NotificationResponse> getUserNotifications() {
        var context = SecurityContextHolder.getContext();
        String userId = context.getAuthentication().getName();

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(UserErrorCode.USER_NOT_EXISTED));

        LocalDateTime now = LocalDateTime.now();
        Pageable limit10 = PageRequest.of(0, 10);

        // ✅ Lấy danh sách thông báo (broadcast + cá nhân)
        List<Notification> notifications =
                notificationRepository.findActiveForUser(userId, now, limit10);

        return notifications.stream()
                .map(n -> {
                    // Lazy create view nếu chưa có (vd broadcast)
                    NotificationView view = notificationViewRepository
                            .findByNotificationAndUser(n, user)
                            .orElseGet(() -> notificationViewRepository.save(
                                    NotificationView.builder()
                                            .notification(n)
                                            .user(user)
                                            .status(NotificationViewStatus.UNREAD)
                                            .build()
                            ));

                    // Bỏ qua nếu user đã xóa (UNACTIVE)
                    if (view.getStatus() == NotificationViewStatus.INACTIVE) return null;

                    NotificationResponse resp = notificationMapper.toResponse(n);
                    resp.setViewed(view.getStatus() == NotificationViewStatus.READ);
                    return resp;
                })
                .filter(Objects::nonNull)
                .toList();
    }

//    public List<NotificationResponse> getNotificationsForUser(String userId) {
//        User user = userRepository.findById(userId).orElseThrow();
//
//        // Lấy tất cả notification (của riêng user + broadcast)
////        Page<Notification> notifications = notificationRepository.findForUser(userId);
//
//        Pageable pageable = PageRequest.of(0, 20); // lấy 20 item đầu tiên
//        Page<Notification> page = notificationRepository.findForUser(userId, pageable);
//        List<Notification> notifications = page.getContent();
//
//
//        List<NotificationResponse> responses = new ArrayList<>();
//        for (Notification n : notifications) {
//            // Check hoặc tạo view (lazy)
//            NotificationView view = notificationViewRepository
//                    .findByNotificationAndUser(n, user)
//                    .orElseGet(() -> notificationViewRepository.save(
//                            NotificationView.builder()
//                                    .notification(n)
//                                    .user(user)
//                                    .status(NotificationViewStatus.UNREAD)
//                                    .build()
//                    ));
//
//            NotificationResponse resp = notificationMapper.toResponse(n);
//            resp.setViewed(view.getStatus() == NotificationViewStatus.READ);
//            responses.add(resp);
//        }
//        return responses;
//    }

    // User đọc notification
    public void markAsRead(Integer notificationId, String userId) {
        User user = userRepository.findById(userId).orElseThrow();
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

        view.setStatus(NotificationViewStatus.READ);
        view.setViewedAt(LocalDateTime.now());
        notificationViewRepository.save(view);
    }
}
