package com.studycafe.dto.inventory.response;

import java.math.BigDecimal;

public record IngredientResponse(
        Long id,
        Long branchId,
        String name,
        String unit,
        BigDecimal stockQty,
        BigDecimal reorderLevel,
        BigDecimal unitCost
) {
}
