package com.studycafe.dto.ordering.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateOrderRequest(
        @NotNull Long visitId,
        @NotNull Long branchId,
        Long staffId
) {
}
