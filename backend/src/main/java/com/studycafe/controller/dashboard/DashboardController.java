package com.studycafe.controller.dashboard;

import com.studycafe.dto.dashboard.response.DashboardSummaryResponse;
import com.studycafe.dto.dashboard.response.ProfitReportResponse;
import com.studycafe.mapper.dashboard.DashboardMapper;
import com.studycafe.service.dashboard.DashboardService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/dashboard")
public class DashboardController {

    private final DashboardService service;
    private final DashboardMapper mapper;

    public DashboardController(DashboardService service, DashboardMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @GetMapping("/summary")
    public DashboardSummaryResponse summary() {
        return mapper.toResponse(service.summary());
    }

    @GetMapping("/profit")
    public ProfitReportResponse profit(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate day
    ) {
        return service.profit(from, to, day);
    }
}
