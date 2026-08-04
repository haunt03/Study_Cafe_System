package com.studycafe.domain.ordering;

import com.studycafe.domain.shared.BaseAggregate;
import com.studycafe.exception.BusinessRuleViolationException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/** Phiếu order POS — DRAFT → CONFIRMED → PAID. */
@Entity
@Table(name = "order_ticket")
public class OrderTicket extends BaseAggregate {

    @Column(name = "visit_id", nullable = false)
    private Long visitId;

    @Column(name = "branch_id", nullable = false)
    private Long branchId;

    @Column(name = "created_by_staff_id")
    private Long createdByStaffId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    protected OrderTicket() {
    }

    public OrderTicket(Long visitId, Long branchId, Long staffId) {
        this.visitId = visitId;
        this.branchId = branchId;
        this.createdByStaffId = staffId;
        status = OrderStatus.DRAFT;
        createdAt = LocalDateTime.now();
    }

    /** Xác nhận order — trừ tồn kho BOM ở tầng service. */
    public void confirm() {
        if (status != OrderStatus.DRAFT) {
            throw new BusinessRuleViolationException("Only draft order can be confirmed");
        }
        status = OrderStatus.CONFIRMED;
    }

    /** BR: không thanh toán order DRAFT; chỉ CONFIRMED → PAID. */
    public void markPaid() {
        if (status == OrderStatus.DRAFT) {
            throw new BusinessRuleViolationException("Cannot pay draft orders");
        }
        if (status != OrderStatus.CONFIRMED) {
            throw new BusinessRuleViolationException("Only confirmed order can be paid");
        }
        status = OrderStatus.PAID;
    }

    public Long getVisitId() {
        return visitId;
    }

    public Long getBranchId() {
        return branchId;
    }

    public Long getCreatedByStaffId() {
        return createdByStaffId;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
