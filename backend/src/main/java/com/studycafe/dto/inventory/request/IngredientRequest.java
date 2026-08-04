package com.studycafe.dto.inventory.request;

import java.math.BigDecimal;

public record IngredientRequest(
        Long branchId,
        String name,
        String unit,
        BigDecimal stockQty,
        BigDecimal reorderLevel
) {
}
