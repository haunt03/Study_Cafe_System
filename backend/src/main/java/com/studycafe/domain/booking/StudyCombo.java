package com.studycafe.domain.booking;

import com.studycafe.domain.shared.BaseAggregate;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.math.BigDecimal;

/** Gói đặt chỗ: số giờ học và một món chọn từ danh sách có sẵn. */
@Entity
@Table(name = "study_combo")
public class StudyCombo extends BaseAggregate {

    @Column(name = "branch_id", nullable = false)
    private Long branchId;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private BigDecimal price;

    @Column(name = "duration_minutes", nullable = false)
    private int durationMinutes;

    @Column(nullable = false)
    private boolean active;

    protected StudyCombo() {
    }

    public StudyCombo(Long branchId, String name, BigDecimal price, int durationMinutes) {
        this.branchId = branchId;
        this.name = name;
        this.price = price;
        this.durationMinutes = durationMinutes;
        this.active = true;
    }

    public Long getBranchId() {
        return branchId;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public boolean isActive() {
        return active;
    }
}
