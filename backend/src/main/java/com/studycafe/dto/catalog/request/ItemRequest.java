package com.studycafe.dto.catalog.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record ItemRequest(
        @NotNull Long categoryId,
        @NotNull Long branchId,
        @NotBlank String name,
        @NotNull BigDecimal price,
        boolean soldOut,
        boolean active
) {
}
