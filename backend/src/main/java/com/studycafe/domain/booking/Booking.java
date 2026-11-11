package com.studycafe.domain.booking;

import com.studycafe.domain.shared.BaseAggregate;
import com.studycafe.exception.BusinessRuleViolationException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/** Đặt bàn — vòng đời PENDING → CONFIRMED → CHECKED_IN / CANCELLED / EXPIRED. */
@Entity
@Table(name = "booking")
public class Booking extends BaseAggregate {

    @Column(name = "branch_id", nullable = false)
    private Long branchId;

    @Column(name = "table_id", nullable = false)
    private Long tableId;

    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    @Column(name = "start_at", nullable = false)
    private LocalDateTime startAt;

    @Column(name = "end_at", nullable = false)
    private LocalDateTime endAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BookingStatus status;

    @Column(name = "confirmed_at")
    private LocalDateTime confirmedAt;

    @Column(name = "cancelled_at")
    private LocalDateTime cancelledAt;

    @Column(name = "expired_at")
    private LocalDateTime expiredAt;

    @Column(name = "placed_at", nullable = false)
    private LocalDateTime placedAt;

    @Column(nullable = false)
    private boolean prepaid;

    @Column(name = "combo_id")
    private Long comboId;

    protected Booking() {
    }

    public Booking(Long branchId, Long tableId, Long customerId, LocalDateTime startAt, LocalDateTime endAt) {
        this(branchId, tableId, customerId, startAt, endAt, LocalDateTime.now());
    }

    public Booking(
            Long branchId,
            Long tableId,
            Long customerId,
            LocalDateTime startAt,
            LocalDateTime endAt,
            LocalDateTime placedAt
    ) {
        if (!endAt.isAfter(startAt)) {
            throw new BusinessRuleViolationException("Booking end must be after start");
        }
        this.branchId = branchId;
        this.tableId = tableId;
        this.customerId = customerId;
        this.startAt = startAt;
        this.endAt = endAt;
        this.placedAt = placedAt;
        this.prepaid = false;
        status = BookingStatus.PENDING;
    }

    /** Xác nhận booking đang chờ. */
    public void confirm(LocalDateTime at) {
        if (status != BookingStatus.PENDING) {
            throw new BusinessRuleViolationException("Only pending booking can be confirmed");
        }
        status = BookingStatus.CONFIRMED;
        confirmedAt = at;
    }

    /** Hủy booking (không hủy khi đã check-in). */
    public void cancel(LocalDateTime at) {
        if (status == BookingStatus.CHECKED_IN) {
            throw new BusinessRuleViolationException("Checked-in booking cannot be cancelled");
        }
        status = BookingStatus.CANCELLED;
        cancelledAt = at;
    }

    /** Trả trước giữ chỗ đến hết giờ grace sau startAt. */
    public void markPrepaid() {
        prepaid = true;
    }

    public void attachCombo(Long comboId) {
        this.comboId = comboId;
    }

    /**
     * Chưa trả trước: giữ chỗ 15 phút kể từ lúc đặt.
     * Đã trả trước: hủy nếu quá 15 phút sau startAt mà chưa check-in.
     * @return true nếu vừa chuyển sang EXPIRED
     */
    public boolean expireIfHoldElapsed(LocalDateTime now) {
        if ((status == BookingStatus.PENDING || status == BookingStatus.CONFIRMED) && holdElapsed(now)) {
            status = BookingStatus.EXPIRED;
            expiredAt = now;
            return true;
        }
        return false;
    }

    /** Check-in chỉ khi booking còn trong cửa sổ giữ chỗ. */
    public void ensureCanCheckIn(LocalDateTime now) {
        if (status != BookingStatus.PENDING && status != BookingStatus.CONFIRMED) {
            throw new BusinessRuleViolationException("Booking cannot be checked in");
        }
        if (holdElapsed(now)) {
            throw new BusinessRuleViolationException("Booking hold expired");
        }
    }

    /** Đánh dấu đã check-in — từ PENDING (chưa trả) hoặc CONFIRMED (đã giữ chỗ). */
    public void markCheckedIn() {
        if (status != BookingStatus.CONFIRMED && status != BookingStatus.PENDING) {
            throw new BusinessRuleViolationException("Only an open booking can be checked in");
        }
        status = BookingStatus.CHECKED_IN;
    }

    private boolean holdElapsed(LocalDateTime now) {
        LocalDateTime deadline = prepaid ? startAt.plusMinutes(15) : placedAt.plusMinutes(15);
        return now.isAfter(deadline);
    }

    /** Kiểm tra trùng khung giờ với booking còn hiệu lực. */
    public boolean overlaps(LocalDateTime start, LocalDateTime end) {
        return status != BookingStatus.CANCELLED
                && status != BookingStatus.EXPIRED
                && start.isBefore(endAt)
                && end.isAfter(startAt);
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

    public BookingStatus getStatus() {
        return status;
    }

    public LocalDateTime getStartAt() {
        return startAt;
    }

    public LocalDateTime getEndAt() {
        return endAt;
    }

    public LocalDateTime getPlacedAt() {
        return placedAt;
    }

    public boolean isPrepaid() {
        return prepaid;
    }

    public Long getComboId() {
        return comboId;
    }
}
