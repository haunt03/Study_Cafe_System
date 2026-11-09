package com.studycafe.domain.ordering;

import com.studycafe.domain.shared.BaseAggregate;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "payment")
public class Payment extends BaseAggregate {

    @Column(name = "visit_id")
    private Long visitId;

    @Column(name = "booking_id")
    private Long bookingId;

    /** PREPAY: giữ chỗ. SETTLEMENT: thanh toán khi checkout. */
    @Column(nullable = false)
    private String kind;

    @Column(nullable = false)
    private BigDecimal amount;

    @Column(nullable = false)
    private String method;

    @Column(nullable = false)
    private String status;

    @Column(name = "paid_at")
    private LocalDateTime paidAt;

    protected Payment() {
    }

    public Payment(Long visitId, BigDecimal amount, String method) {
        this.visitId = visitId;
        this.amount = amount;
        this.method = method;
        this.kind = "SETTLEMENT";
        status = "SUCCESS";
        paidAt = LocalDateTime.now();
    }

    /** Khách trả trước phí ngồi để giữ bàn. */
    public static Payment prepay(Long bookingId, BigDecimal amount, String method) {
        Payment payment = new Payment();
        payment.bookingId = bookingId;
        payment.amount = amount;
        payment.method = method;
        payment.kind = "PREPAY";
        payment.status = "SUCCESS";
        payment.paidAt = LocalDateTime.now();
        return payment;
    }

    public Long getVisitId() {
        return visitId;
    }

    public Long getBookingId() {
        return bookingId;
    }

    public String getKind() {
        return kind;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getMethod() {
        return method;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getPaidAt() {
        return paidAt;
    }
}
