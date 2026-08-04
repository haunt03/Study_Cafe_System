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

    @Column(name = "visit_id", nullable = false)
    private Long visitId;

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
        status = "SUCCESS";
        paidAt = LocalDateTime.now();
    }

    public Long getVisitId() {
        return visitId;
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
