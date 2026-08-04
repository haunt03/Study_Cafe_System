package com.studycafe.domain.facility;

import com.studycafe.domain.shared.BaseAggregate;
import com.studycafe.exception.BusinessRuleViolationException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

/** Bàn học — trạng thái điều khiển luồng walk-in vs đặt trước. */
@Entity
@Table(name = "cafe_table")
public class CafeTable extends BaseAggregate {

    @Column(name = "branch_id", nullable = false)
    private Long branchId;

    @Column(name = "area_id", nullable = false)
    private Long areaId;

    @Column(nullable = false)
    private String code;

    @Column(nullable = false)
    private int capacity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TableStatus status;

    protected CafeTable() {
    }

    public CafeTable(Long branchId, Long areaId, String code, int capacity) {
        this.branchId = branchId;
        this.areaId = areaId;
        this.code = code;
        this.capacity = capacity;
        this.status = TableStatus.EMPTY;
    }

    /** Walk-in: chỉ check-in khi bàn đang EMPTY. */
    public void checkIn() {
        if (status != TableStatus.EMPTY) {
            throw new BusinessRuleViolationException("Cannot check-in unless table is EMPTY");
        }
        status = TableStatus.CHECKIN;
    }

    /**
     * Check-in từ booking đã xác nhận: bàn phải đang BOOKED (đã giữ chỗ).
     * Khác walk-in — walk-in yêu cầu EMPTY, đặt trước chuyển BOOKED → CHECKIN.
     */
    public void checkInFromBooking() {
        if (status != TableStatus.BOOKED) {
            throw new BusinessRuleViolationException("Cannot check-in from booking unless table is BOOKED");
        }
        status = TableStatus.CHECKIN;
    }

    /** Giữ bàn khi xác nhận booking — chỉ từ EMPTY. */
    public void book() {
        if (status != TableStatus.EMPTY) {
            throw new BusinessRuleViolationException("Only an empty table can be booked");
        }
        status = TableStatus.BOOKED;
    }

    /** Trả bàn về trống sau checkout hoặc hủy booking. */
    public void free() {
        status = TableStatus.EMPTY;
    }

    public void changeStatus(TableStatus status) {
        this.status = status;
    }

    public void update(Long areaId, String code, int capacity) {
        this.areaId = areaId;
        this.code = code;
        this.capacity = capacity;
    }

    public Long getBranchId() {
        return branchId;
    }

    public Long getAreaId() {
        return areaId;
    }

    public TableStatus getStatus() {
        return status;
    }

    public String getCode() {
        return code;
    }

    public int getCapacity() {
        return capacity;
    }
}
