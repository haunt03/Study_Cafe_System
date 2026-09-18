package com.studycafe.service.dashboard;

import com.studycafe.dto.dashboard.response.TopItemResponse;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowCallbackHandler;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Tổng hợp dashboard — doanh thu hôm nay, occupancy bàn, top món bán chạy. */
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

        List<TopItemResponse> topItems = queryTopSellingItems();

        return new DashboardSummary(revenue, occupancy, topItems);
    }

    /** Top 10 món bán chạy trong ngày. */
    private List<TopItemResponse> queryTopSellingItems() {
        String sql = """
            SELECT mi.name, SUM(oi.quantity) as total_qty, SUM(oi.quantity * oi.unit_price) as total_revenue
            FROM order_item oi
            JOIN order_ticket ot ON oi.order_id = ot.id
            JOIN payment p ON p.visit_id = ot.visit_id
            JOIN menu_item mi ON oi.menu_item_id = mi.id
            WHERE p.status = 'SUCCESS' AND DATE(p.paid_at) = CURRENT_DATE
            GROUP BY mi.id, mi.name
            ORDER BY total_qty DESC
            LIMIT 10
            """;

        List<TopItemResponse> result = new java.util.ArrayList<>();
        jdbc.query(sql, rs -> {
            result.add(new TopItemResponse(
                    rs.getString("name"),
                    rs.getLong("total_qty"),
                    rs.getLong("total_revenue")
            ));
        });
        return result;
    }

    public record DashboardSummary(
            BigDecimal revenueToday,
            Map<String, Integer> tableOccupancy,
            List<TopItemResponse> topItems
    ) {
    }
}
