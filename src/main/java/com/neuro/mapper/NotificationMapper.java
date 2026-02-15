package com.neuro.mapper;

import com.neuro.dto.response.notification.NotificationResponse;
import com.neuro.entity.Notification;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(componentModel = "spring")
public interface NotificationMapper {

    @Mapping(source = "sender.userId", target = "senderId")
    @Mapping(source = "recipient.userId", target = "recipientId")
    @Mapping(target = "viewed", ignore = true)
    NotificationResponse toResponse(Notification notification);

    // Trick: MapStruct không tự map boolean param ngoài entity → mình dùng @Named
    @Named("defaultViewed")
    static boolean mapViewed(Notification notification, boolean viewed) {
        return viewed;
    }
}
