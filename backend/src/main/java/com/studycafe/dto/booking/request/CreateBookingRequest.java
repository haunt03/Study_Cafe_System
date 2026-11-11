package com.studycafe.dto.booking.request;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

public record CreateBookingRequest(
        @NotNull Long branchId,
        @NotNull Long tableId,
        @NotNull Long customerId,
        @NotNull LocalDateTime startAt,
        @NotNull LocalDateTime endAt,
        Long comboId,
        Long includedMenuItemId,
        List<Long> menuItemIds
) {
}
