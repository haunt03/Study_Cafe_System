package com.studycafe.mapper.notification;

import com.studycafe.domain.notification.Notification;
import com.studycafe.dto.notification.response.NotificationResponse;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class NotificationMapper {

    public NotificationResponse toResponse(Notification notification) {
        return new NotificationResponse(
                notification.getId(),
                notification.getRecipientId(),
                notification.getType(),
                notification.getPayload(),
                notification.getSentAt()
        );
    }

    public List<NotificationResponse> toResponseList(List<Notification> notifications) {
        return notifications.stream().map(this::toResponse).toList();
    }
}
