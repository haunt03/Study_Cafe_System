package com.studycafe.dto.booking.response;

import java.math.BigDecimal;
import java.util.List;

public record ComboResponse(
        Long id,
        Long branchId,
        String name,
        BigDecimal price,
        int durationMinutes,
        List<ComboOptionResponse> options
) {
}
