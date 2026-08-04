package com.studycafe.dto.ordering.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentResponse(
        Long id,
        Long visitId,
        BigDecimal amount,
        String method,
        String status,
        LocalDateTime paidAt
) {
}
