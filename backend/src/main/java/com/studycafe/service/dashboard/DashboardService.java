package com.studycafe.service.dashboard;

import com.studycafe.dto.dashboard.response.ProfitReportResponse;
import com.studycafe.dto.dashboard.response.TopItemResponse;
import com.studycafe.exception.BusinessRuleViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowCallbackHandler;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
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

    /**
     * Doanh thu, giá vốn xuất kho và lợi nhuận theo ngày trong khoảng,
     * kèm chi tiết theo giờ của một ngày.
     */
    public ProfitReportResponse profit(LocalDate from, LocalDate to, LocalDate day) {
        LocalDate end = to == null ? LocalDate.now() : to;
        LocalDate start = from == null ? end.minusDays(6) : from;
        LocalDate hourDay = day == null ? end : day;
        if (end.isBefore(start)) {
            throw new BusinessRuleViolationException("Report end must be on or after start");
        }
        if (start.plusDays(62).isBefore(end)) {
            throw new BusinessRuleViolationException("Report range cannot exceed 62 days");
        }
        Map<LocalDate, BigDecimal> revenueByDay = moneyByDate(
                "SELECT DATE(paid_at), COALESCE(SUM(amount),0) FROM payment WHERE status='SUCCESS' AND paid_at>=? AND paid_at<? GROUP BY DATE(paid_at)",
                start.atStartOfDay(),
                end.plusDays(1).atStartOfDay()
        );
        Map<LocalDate, BigDecimal> cogsByDay = moneyByDate(
                "SELECT DATE(created_at), COALESCE(SUM(qty * unit_cost),0) FROM inventory_tx WHERE type='OUT' AND created_at>=? AND created_at<? GROUP BY DATE(created_at)",
                start.atStartOfDay(),
                end.plusDays(1).atStartOfDay()
        );
        List<ProfitReportResponse.Bucket> byDay = new ArrayList<>();
        for (LocalDate cursor = start; !cursor.isAfter(end); cursor = cursor.plusDays(1)) {
            byDay.add(bucket(cursor.toString(), revenueByDay.get(cursor), cogsByDay.get(cursor)));
        }
        Map<Integer, BigDecimal> revenueByHour = moneyByHour(
                "SELECT HOUR(paid_at), COALESCE(SUM(amount),0) FROM payment WHERE status='SUCCESS' AND paid_at>=? AND paid_at<? GROUP BY HOUR(paid_at)",
                hourDay.atStartOfDay(),
                hourDay.plusDays(1).atStartOfDay()
        );
        Map<Integer, BigDecimal> cogsByHour = moneyByHour(
                "SELECT HOUR(created_at), COALESCE(SUM(qty * unit_cost),0) FROM inventory_tx WHERE type='OUT' AND created_at>=? AND created_at<? GROUP BY HOUR(created_at)",
                hourDay.atStartOfDay(),
                hourDay.plusDays(1).atStartOfDay()
        );
        List<ProfitReportResponse.Bucket> byHour = new ArrayList<>();
        for (int hour = 0; hour < 24; hour++) {
            byHour.add(bucket(String.format("%02d:00", hour), revenueByHour.get(hour), cogsByHour.get(hour)));
        }
        return new ProfitReportResponse(start, end, hourDay, byDay, byHour);
    }

    private ProfitReportResponse.Bucket bucket(String label, BigDecimal revenue, BigDecimal cogs) {
        BigDecimal rev = revenue == null ? BigDecimal.ZERO : revenue;
        BigDecimal cost = cogs == null ? BigDecimal.ZERO : cogs;
        return new ProfitReportResponse.Bucket(label, rev, cost, rev.subtract(cost));
    }

    private Map<LocalDate, BigDecimal> moneyByDate(String sql, LocalDateTime from, LocalDateTime to) {
        Map<LocalDate, BigDecimal> values = new LinkedHashMap<>();
        jdbc.query(sql, rs -> {
            values.put(rs.getDate(1).toLocalDate(), rs.getBigDecimal(2));
        }, from, to);
        return values;
    }

    private Map<Integer, BigDecimal> moneyByHour(String sql, LocalDateTime from, LocalDateTime to) {
        Map<Integer, BigDecimal> values = new LinkedHashMap<>();
        jdbc.query(sql, rs -> {
            values.put(rs.getInt(1), rs.getBigDecimal(2));
        }, from, to);
        return values;
    }

    public record DashboardSummary(
            BigDecimal revenueToday,
            Map<String, Integer> tableOccupancy,
            List<TopItemResponse> topItems
    ) {
    }
}
