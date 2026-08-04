package com.studycafe.mapper.audit;

import com.studycafe.domain.audit.AuditLog;
import com.studycafe.dto.audit.response.AuditLogResponse;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AuditMapper {

    public AuditLogResponse toResponse(AuditLog log) {
        return new AuditLogResponse(
                log.getId(),
                log.getActorId(),
                log.getAction(),
                log.getEntityType(),
                log.getEntityId(),
                log.getDetail(),
                log.getAt()
        );
    }

    public List<AuditLogResponse> toResponseList(List<AuditLog> logs) {
        return logs.stream().map(this::toResponse).toList();
    }
}
