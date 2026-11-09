package com.studycafe.dto.ordering.response;

import java.math.BigDecimal;

public record VisitBillResponse(
        Long visitId,
        BigDecimal seatFee,
        BigDecimal foodAmount,
        BigDecimal prepaid,
        BigDecimal due
) {
}
