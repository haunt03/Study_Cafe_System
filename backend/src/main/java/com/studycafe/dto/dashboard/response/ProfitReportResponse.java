package com.studycafe.dto.dashboard.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record ProfitReportResponse(
        LocalDate from,
        LocalDate to,
        LocalDate day,
        List<Bucket> byDay,
        List<Bucket> byHour
) {
    public record Bucket(String label, BigDecimal revenue, BigDecimal cogs, BigDecimal profit) {
    }
}
