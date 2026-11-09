package com.studycafe.domain.visit;

import com.studycafe.domain.facility.AccessoryCheckResult;
import com.studycafe.domain.shared.BaseAggregate;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

/** Kết quả kiểm tra từng phụ kiện. */
@Entity
@Table(name = "visit_inspection_item")
public class VisitInspectionItem extends BaseAggregate {

    @Column(name = "inspection_id", nullable = false)
    private Long inspectionId;

    @Column(name = "accessory_id", nullable = false)
    private Long accessoryId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AccessoryCheckResult result;

    private String note;

    protected VisitInspectionItem() {
    }

    public VisitInspectionItem(Long inspectionId, Long accessoryId, AccessoryCheckResult result, String note) {
        this.inspectionId = inspectionId;
        this.accessoryId = accessoryId;
        this.result = result;
        this.note = note;
    }

    public Long getInspectionId() {
        return inspectionId;
    }

    public Long getAccessoryId() {
        return accessoryId;
    }

    public AccessoryCheckResult getResult() {
        return result;
    }

    public String getNote() {
        return note;
    }
}
