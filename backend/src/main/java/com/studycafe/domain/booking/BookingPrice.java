package com.studycafe.domain.booking;

import com.studycafe.domain.facility.Area;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

/** Giá đặt chỗ: gói combo cố định, hoặc phí ngồi theo khu cộng món tự chọn. */
public final class BookingPrice {

    private BookingPrice() {
    }

    public static BigDecimal seat(Area area, StudyCombo combo, LocalDateTime start, LocalDateTime end) {
        if (combo == null) {
            return area.calculateSeatFee(start, end);
        }
        long minutes = Math.max(1, Duration.between(start, end).toMinutes());
        BigDecimal fee = combo.getPrice();
        if (minutes > combo.getDurationMinutes()) {
            long extraHours = (minutes - combo.getDurationMinutes() + 59) / 60;
            fee = fee.add(area.getHourlyRate().multiply(BigDecimal.valueOf(extraHours)));
        }
        return fee.setScale(2, RoundingMode.HALF_UP);
    }

    public static BigDecimal total(
            Area area,
            StudyCombo combo,
            List<BigDecimal> extraPrices,
            LocalDateTime start,
            LocalDateTime end
    ) {
        BigDecimal extras = extraPrices.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        return seat(area, combo, start, end).add(extras).setScale(2, RoundingMode.HALF_UP);
    }
}
