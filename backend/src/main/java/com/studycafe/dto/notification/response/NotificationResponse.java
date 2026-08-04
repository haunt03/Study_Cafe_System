package com.studycafe.dto.notification.response;

import java.time.LocalDateTime;

public record NotificationResponse(
        Long id,
        Long recipientId,
        String type,
        String payload,
        LocalDateTime sentAt
) {
}
