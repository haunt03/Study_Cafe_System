package com.studycafe.dto.catalog.response;

import java.math.BigDecimal;

public record MenuItemResponse(
        Long id,
        Long categoryId,
        Long branchId,
        String name,
        BigDecimal price,
        boolean soldOut,
        boolean active
) {
}
