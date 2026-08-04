package com.studycafe.service.audit;

import com.studycafe.domain.audit.AuditLog;
import com.studycafe.repository.audit.AuditLogRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/** Ghi và tra cứu audit log. */
@Service
public class AuditService {

    private final AuditLogRepository logs;

    public AuditService(AuditLogRepository logs) {
        this.logs = logs;
    }

    /** Ghi một sự kiện audit. */
    public void record(Long actor, String action, String type, Long id, String detail) {
        logs.save(new AuditLog(actor, action, type, id, detail));
    }

    public List<AuditLog> recent() {
        return logs.findAll();
    }
}
