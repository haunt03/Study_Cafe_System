package com.studycafe.dto.ordering.response;

import java.math.BigDecimal;

public record OrderItemResponse(
        Long id,
        Long orderId,
        Long menuItemId,
        int quantity,
        BigDecimal unitPrice
) {
}
