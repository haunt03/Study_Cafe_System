package com.studycafe.controller.audit;

import com.studycafe.dto.audit.response.AuditLogResponse;
import com.studycafe.mapper.audit.AuditMapper;
import com.studycafe.service.audit.AuditService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/audit")
public class AuditController {

    private final AuditService service;
    private final AuditMapper mapper;

    public AuditController(AuditService service, AuditMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @GetMapping
    public List<AuditLogResponse> recent() {
        return mapper.toResponseList(service.recent());
    }
}
