package com.studycafe.dto.visit.response;

import java.time.LocalDateTime;

public record VisitResponse(
        Long id,
        Long branchId,
        Long tableId,
        Long customerId,
        Long bookingId,
        LocalDateTime checkedInAt,
        LocalDateTime checkedOutAt,
        String status
) {
}
