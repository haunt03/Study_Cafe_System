package com.studycafe.domain.visit;

import com.studycafe.domain.facility.AccessoryCheckResult;
import com.studycafe.domain.shared.BaseAggregate;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

/** Phiếu kiểm tra đồ dùng trước khi checkout. */
@Entity
@Table(name = "visit_inspection")
public class VisitInspection extends BaseAggregate {

    @Column(name = "visit_id", nullable = false, unique = true)
    private Long visitId;

    @Column(name = "inspected_at", nullable = false)
    private java.time.LocalDateTime inspectedAt;

    @Column(name = "inspector_id")
    private Long inspectorId;

    @Column(name = "all_ok", nullable = false)
    private boolean allOk;

    protected VisitInspection() {
    }

    public VisitInspection(Long visitId, Long inspectorId, boolean allOk, java.time.LocalDateTime at) {
        this.visitId = visitId;
        this.inspectorId = inspectorId;
        this.allOk = allOk;
        this.inspectedAt = at;
    }

    public Long getVisitId() {
        return visitId;
    }

    public java.time.LocalDateTime getInspectedAt() {
        return inspectedAt;
    }

    public Long getInspectorId() {
        return inspectorId;
    }

    public boolean isAllOk() {
        return allOk;
    }
}
