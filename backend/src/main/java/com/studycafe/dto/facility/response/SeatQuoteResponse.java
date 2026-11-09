package com.studycafe.dto.facility.response;

import java.math.BigDecimal;

public record SeatQuoteResponse(
        Long tableId,
        String tableCode,
        String areaName,
        String pricingMode,
        BigDecimal hourlyRate,
        long minutes,
        BigDecimal seatFee
) {
}
