package com.studycafe.domain.facility;

import com.studycafe.domain.shared.BaseAggregate;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;

/** Khu vực thuộc một tầng — cấu hình giá ngồi riêng. */
@Entity
@Table(name = "area")
public class Area extends BaseAggregate {

    @Column(name = "branch_id", nullable = false)
    private Long branchId;

    @Column(name = "floor_id", nullable = false)
    private Long floorId;

    @Column(nullable = false)
    private String name;

    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "pricing_mode", nullable = false)
    private AreaPricingMode pricingMode;

    @Column(name = "hourly_rate", nullable = false)
    private BigDecimal hourlyRate;

    @Column(name = "combo_price")
    private BigDecimal comboPrice;

    @Column(name = "combo_duration_minutes")
    private Integer comboDurationMinutes;

    @Column(name = "combo_includes_drink", nullable = false)
    private boolean comboIncludesDrink;

    @Column(name = "combo_drink_note")
    private String comboDrinkNote;

    protected Area() {
    }

    public Area(Long branchId, Long floorId, String name, String description) {
        this.branchId = branchId;
        this.floorId = floorId;
        this.name = name;
        this.description = description;
        this.pricingMode = AreaPricingMode.HOURLY;
        this.hourlyRate = BigDecimal.ZERO;
        this.comboIncludesDrink = false;
    }

    public void update(String name, String description, Long floorId) {
        this.name = name;
        this.description = description;
        if (floorId != null) {
            this.floorId = floorId;
        }
    }

    /** Cập nhật bảng giá khu (theo giờ hoặc combo). */
    public void updatePricing(
            AreaPricingMode mode,
            BigDecimal hourlyRate,
            BigDecimal comboPrice,
            Integer comboDurationMinutes,
            boolean comboIncludesDrink,
            String comboDrinkNote
    ) {
        this.pricingMode = mode;
        this.hourlyRate = hourlyRate == null ? BigDecimal.ZERO : hourlyRate;
        this.comboPrice = comboPrice;
        this.comboDurationMinutes = comboDurationMinutes;
        this.comboIncludesDrink = comboIncludesDrink;
        this.comboDrinkNote = comboDrinkNote;
    }

    /**
     * Tính phí ngồi theo cấu hình khu.
     * HOURLY: làm tròn lên theo giờ. COMBO: giá gói; quá giờ cộng thêm hourly.
     */
    public BigDecimal calculateSeatFee(LocalDateTime start, LocalDateTime end) {
        long minutes = Math.max(1, Duration.between(start, end).toMinutes());
        if (pricingMode == AreaPricingMode.COMBO && comboPrice != null && comboDurationMinutes != null) {
            BigDecimal fee = comboPrice;
            if (minutes > comboDurationMinutes) {
                long extraHours = (minutes - comboDurationMinutes + 59) / 60;
                fee = fee.add(hourlyRate.multiply(BigDecimal.valueOf(extraHours)));
            }
            return fee.setScale(2, RoundingMode.HALF_UP);
        }
        long hours = (minutes + 59) / 60;
        return hourlyRate.multiply(BigDecimal.valueOf(hours)).setScale(2, RoundingMode.HALF_UP);
    }

    public Long getBranchId() {
        return branchId;
    }

    public Long getFloorId() {
        return floorId;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public AreaPricingMode getPricingMode() {
        return pricingMode;
    }

    public BigDecimal getHourlyRate() {
        return hourlyRate;
    }

    public BigDecimal getComboPrice() {
        return comboPrice;
    }

    public Integer getComboDurationMinutes() {
        return comboDurationMinutes;
    }

    public boolean isComboIncludesDrink() {
        return comboIncludesDrink;
    }

    public String getComboDrinkNote() {
        return comboDrinkNote;
    }
}
