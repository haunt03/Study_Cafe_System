package com.studycafe.dto.facility.response;

import com.studycafe.domain.facility.AreaPricingMode;

import java.math.BigDecimal;

public record AreaResponse(
        Long id,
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
