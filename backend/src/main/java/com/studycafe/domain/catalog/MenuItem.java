package com.studycafe.domain.catalog;

import com.studycafe.domain.shared.BaseAggregate;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "menu_item")
public class MenuItem extends BaseAggregate {

    @Column(name = "category_id", nullable = false)
    private Long categoryId;

    @Column(name = "branch_id", nullable = false)
    private Long branchId;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private BigDecimal price;

    @Column(name = "sold_out", nullable = false)
    private boolean soldOut;

    @Column(nullable = false)
    private boolean active;

    protected MenuItem() {
    }

    public MenuItem(Long categoryId, Long branchId, String name, BigDecimal price) {
        this.categoryId = categoryId;
        this.branchId = branchId;
        this.name = name;
        this.price = price;
        active = true;
    }

    public void update(String name, BigDecimal price, boolean soldOut, boolean active) {
        this.name = name;
        this.price = price;
        this.soldOut = soldOut;
        this.active = active;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public Long getBranchId() {
        return branchId;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public boolean isSoldOut() {
        return soldOut;
    }

    public boolean isActive() {
        return active;
    }
}
