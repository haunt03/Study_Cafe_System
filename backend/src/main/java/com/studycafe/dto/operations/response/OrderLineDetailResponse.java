package com.studycafe.dto.operations.response;

import java.math.BigDecimal;

public record OrderLineDetailResponse(
        Long id,
        Long menuItemId,
        String menuItemName,
        int quantity,
        BigDecimal unitPrice,
        BigDecimal lineTotal
) {
}
