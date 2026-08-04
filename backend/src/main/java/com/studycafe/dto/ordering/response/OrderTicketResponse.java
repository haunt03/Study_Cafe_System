package com.studycafe.dto.ordering.response;

import java.time.LocalDateTime;

public record OrderTicketResponse(
        Long id,
        Long visitId,
        Long branchId,
        Long createdByStaffId,
        String status,
        LocalDateTime createdAt
) {
}
