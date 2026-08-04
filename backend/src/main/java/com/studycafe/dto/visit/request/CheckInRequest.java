package com.studycafe.dto.visit.request;

import jakarta.validation.constraints.NotNull;

public record CheckInRequest(
        @NotNull Long tableId,
        @NotNull Long customerId,
        Long bookingId
) {
}
