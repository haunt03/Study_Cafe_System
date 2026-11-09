package com.studycafe.dto.facility.request;

import com.studycafe.domain.facility.AreaPricingMode;

import java.math.BigDecimal;

public record AreaRequest(
        Long branchId,
        Long floorId,
        String name,
        String description,
        AreaPricingMode pricingMode,
        BigDecimal hourlyRate,
        BigDecimal comboPrice,
        Integer comboDurationMinutes,
        boolean comboIncludesDrink,
        String comboDrinkNote
) {
}
