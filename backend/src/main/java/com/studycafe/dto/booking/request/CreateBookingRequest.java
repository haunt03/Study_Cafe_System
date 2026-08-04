package com.studycafe.dto.booking.request;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record CreateBookingRequest(
        @NotNull Long branchId,
        @NotNull Long tableId,
        @NotNull Long customerId,
        @NotNull LocalDateTime startAt,
        @NotNull LocalDateTime endAt
) {
}
