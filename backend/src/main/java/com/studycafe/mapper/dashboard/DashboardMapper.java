package com.studycafe.mapper.dashboard;

import com.studycafe.dto.dashboard.response.DashboardSummaryResponse;
import com.studycafe.service.dashboard.DashboardService;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DashboardMapper {

    public DashboardSummaryResponse toResponse(DashboardService.DashboardSummary summary) {
        return new DashboardSummaryResponse(
                summary.revenueToday(),
                summary.tableOccupancy(),
                summary.topItems()
        );
    }
}
