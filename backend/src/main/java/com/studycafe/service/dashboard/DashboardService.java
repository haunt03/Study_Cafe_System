package com.studycafe.service.dashboard;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowCallbackHandler;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Tổng hợp dashboard — doanh thu hôm nay, occupancy bàn. */
@Service
public class DashboardService {

    private final JdbcTemplate jdbc;

    public DashboardService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** Số liệu tóm tắt cho manager/admin. */
    public DashboardSummary summary() {
        BigDecimal revenue = jdbc.queryForObject(
                "SELECT COALESCE(SUM(amount),0) FROM payment WHERE status='SUCCESS' AND DATE(paid_at)=CURRENT_DATE",
                BigDecimal.class
        );
        Map<String, Integer> occupancy = new LinkedHashMap<>();
        RowCallbackHandler handler = rs -> occupancy.put(rs.getString(1), rs.getInt(2));
        jdbc.query("SELECT status,COUNT(*) FROM cafe_table GROUP BY status", handler);
        return new DashboardSummary(revenue, occupancy, List.of());
    }

    public record DashboardSummary(
            BigDecimal revenueToday,
            Map<String, Integer> tableOccupancy,
            List<Object> topItems
    ) {
    }
}
