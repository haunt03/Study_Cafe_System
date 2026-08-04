package com.studycafe.domain.catalog;

import com.studycafe.domain.shared.BaseAggregate;
import jakarta.persistence.*;

@Entity
@Table(name = "menu_category")
public class MenuCategory extends BaseAggregate {
    @Column(name = "branch_id", nullable = false)
    private Long branchId;
    @Column(nullable = false)
    private String name;
    @Column(name = "sort_order", nullable = false)
    private int sortOrder;

    protected MenuCategory() {
    }

    public MenuCategory(Long branchId, String name, int sortOrder) {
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
