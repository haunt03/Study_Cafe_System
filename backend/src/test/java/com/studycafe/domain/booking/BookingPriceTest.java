package com.studycafe.domain.booking;

import com.studycafe.domain.facility.Area;
import com.studycafe.domain.facility.AreaPricingMode;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BookingPriceTest {

    @Test
    void presetComboIsFixedPriceInsidePackage() {
        Area area = hourlyArea();
        StudyCombo combo = new StudyCombo(1L, "5 giờ học + 1 món", new BigDecimal("50000"), 300);
        LocalDateTime start = LocalDateTime.now();
        assertEquals(new BigDecimal("50000.00"),
                BookingPrice.seat(area, combo, start, start.plusMinutes(300)));
    }

    @Test
    void presetComboAddsHourlyOverage() {
        Area area = hourlyArea();
        StudyCombo combo = new StudyCombo(1L, "5 giờ học + 1 món", new BigDecimal("50000"), 300);
        LocalDateTime start = LocalDateTime.now();
        assertEquals(new BigDecimal("75000.00"),
                BookingPrice.seat(area, combo, start, start.plusMinutes(301)));
    }

    @Test
    void customMenuItemsAddToHourlySeat() {
        Area area = hourlyArea();
        LocalDateTime start = LocalDateTime.now();
        BigDecimal total = BookingPrice.total(
                area, null, List.of(new BigDecimal("25000"), new BigDecimal("15000")),
                start, start.plusMinutes(60));
        assertEquals(new BigDecimal("65000.00"), total);
    }

    private static Area hourlyArea() {
        Area area = new Area(1L, 1L, "Quiet", "silent");
        area.updatePricing(AreaPricingMode.HOURLY, new BigDecimal("25000"), null, null, false, null);
        return area;
    }
}
