package com.studycafe.domain.facility;

import com.studycafe.domain.shared.BaseAggregate;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

/** Tầng trong chi nhánh — chứa các khu vực. */
@Entity
@Table(name = "cafe_floor")
public class CafeFloor extends BaseAggregate {

    @Column(name = "branch_id", nullable = false)
    private Long branchId;

    @Column(nullable = false)
    private String name;

    @Column(name = "sort_order", nullable = false)
    private int sortOrder;

    protected CafeFloor() {
    }

    public CafeFloor(Long branchId, String name, int sortOrder) {
        this.branchId = branchId;
        this.name = name;
        this.sortOrder = sortOrder;
    }

    public void update(String name, int sortOrder) {
        this.name = name;
        this.sortOrder = sortOrder;
    }

    public Long getBranchId() {
        return branchId;
    }

    public String getName() {
        return name;
    }

    public int getSortOrder() {
        return sortOrder;
    }
}
