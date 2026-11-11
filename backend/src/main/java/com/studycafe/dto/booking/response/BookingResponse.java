package com.studycafe.dto.booking.response;

import java.time.LocalDateTime;

public record BookingResponse(
        Long id,
        Long branchId,
        Long tableId,
        Long customerId,
        LocalDateTime startAt,
        LocalDateTime endAt,
        String status,
        boolean prepaid,
        Long comboId
) {
}
