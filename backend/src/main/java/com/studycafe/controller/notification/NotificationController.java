package com.studycafe.controller.notification;

import com.studycafe.dto.notification.response.NotificationResponse;
import com.studycafe.mapper.notification.NotificationMapper;
import com.studycafe.service.notification.NotificationService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {

    private final NotificationService service;
    private final NotificationMapper mapper;

    public NotificationController(NotificationService service, NotificationMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @GetMapping
    public List<NotificationResponse> list() {
        return mapper.toResponseList(service.listAll());
    }
}
