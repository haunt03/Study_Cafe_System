package com.studycafe.service.notification;

import com.studycafe.domain.notification.Notification;
import com.studycafe.repository.notification.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Thông báo hệ thống — đọc danh sách. */
@Service
@Transactional(readOnly = true)
public class NotificationService {

    private final NotificationRepository notifications;

    public NotificationService(NotificationRepository notifications) {
        this.notifications = notifications;
    }

    public List<Notification> listAll() {
        return notifications.findAll();
    }
}
