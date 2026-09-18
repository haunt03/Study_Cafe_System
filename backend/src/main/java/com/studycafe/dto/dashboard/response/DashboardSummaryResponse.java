package com.studycafe.dto.dashboard.response;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record DashboardSummaryResponse(
        BigDecimal revenueToday,
        Map<String, Integer> tableOccupancy,
        List<TopItemResponse> topItems
) {
}
