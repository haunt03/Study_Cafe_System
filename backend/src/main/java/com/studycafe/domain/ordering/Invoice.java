package com.studycafe.domain.ordering;

import com.studycafe.domain.shared.BaseAggregate;
import jakarta.persistence.*;
import java.math.*;
import java.time.*;
import java.util.UUID;

@Entity
@Table(name = "invoice")
public class Invoice extends BaseAggregate {
    @Column(name = "payment_id", nullable = false, unique = true)
    private Long paymentId;
    @Column(nullable = false, unique = true)
    private String code;
    @Column(name = "issued_at", nullable = false)
    private LocalDateTime issuedAt;
    @Column(nullable = false)
    private BigDecimal total;

    protected Invoice() {
    }

    public Invoice(Long paymentId, BigDecimal total) {
        this.paymentId = paymentId;
        this.total = total;
        this.code = "INV-" + UUID.randomUUID();
        this.issuedAt = LocalDateTime.now();
    }
}
