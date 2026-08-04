package com.studycafe.dto.audit.response;

import java.time.LocalDateTime;

public record AuditLogResponse(
        Long id,
        Long actorId,
        String action,
        String entityType,
        Long entityId,
        String detail,
        LocalDateTime at
) {
}
