package com.studycafe.domain.visit;

import com.studycafe.domain.shared.BaseAggregate;
import com.studycafe.exception.BusinessRuleViolationException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/** Phiên ngồi bàn — từ check-in đến checkout/thanh toán. */
@Entity
@Table(name = "visit")
public class Visit extends BaseAggregate {

    @Column(name = "branch_id", nullable = false)
    private Long branchId;

    @Column(name = "table_id", nullable = false)
    private Long tableId;

    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    @Column(name = "booking_id")
    private Long bookingId;

    @Column(name = "checked_in_at", nullable = false)
    private LocalDateTime checkedInAt;

    @Column(name = "checked_out_at")
    private LocalDateTime checkedOutAt;

    @Column(name = "seat_time_started_at", nullable = false)
    private LocalDateTime seatTimeStartedAt;

    @Column(name = "seat_time_ended_at")
    private LocalDateTime seatTimeEndedAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VisitStatus status;

    protected Visit() {
    }

    public Visit(Long branchId, Long tableId, Long customerId, Long bookingId, LocalDateTime at) {
        this.branchId = branchId;
        this.tableId = tableId;
        this.customerId = customerId;
        this.bookingId = bookingId;
        this.checkedInAt = at;
        this.seatTimeStartedAt = at;
        status = VisitStatus.ACTIVE;
    }

    /** Kết thúc visit sau thanh toán — chỉ ACTIVE. */
    public void complete(LocalDateTime at) {
        if (status != VisitStatus.ACTIVE) {
            throw new BusinessRuleViolationException("Only active visit can be completed");
        }
        status = VisitStatus.COMPLETED;
        checkedOutAt = at;
        seatTimeEndedAt = at;
    }

    public Long getBranchId() {
        return branchId;
    }

    public Long getTableId() {
        return tableId;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public Long getBookingId() {
        return bookingId;
    }

    public LocalDateTime getCheckedInAt() {
        return checkedInAt;
    }

    public LocalDateTime getCheckedOutAt() {
        return checkedOutAt;
    }

    public VisitStatus getStatus() {
        return status;
    }
}
