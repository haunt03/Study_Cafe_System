package com.studycafe.dto.inventory.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record InventoryTransactionResponse(
        Long id,
        Long ingredientId,
        String type,
        BigDecimal qty,
        String refType,
        Long refId,
        LocalDateTime createdAt
) {
}
