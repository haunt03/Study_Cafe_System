package com.studycafe.dto.catalog.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CategoryRequest(
        @NotNull Long branchId,
        @NotBlank String name,
        int sortOrder
) {
}
