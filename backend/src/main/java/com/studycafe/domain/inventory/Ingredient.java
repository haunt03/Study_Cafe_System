package com.studycafe.domain.inventory;

import com.studycafe.exception.BusinessRuleViolationException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.math.BigDecimal;

/** Nguyên liệu tồn kho — trừ/cộng khi confirm order hoặc nhập kho. */
@Entity
@Table(name = "ingredient")
public class Ingredient extends com.studycafe.domain.shared.BaseAggregate {

    @Column(name = "branch_id", nullable = false)
    private Long branchId;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String unit;

    @Column(name = "stock_qty", nullable = false)
    private BigDecimal stockQty;

    @Column(name = "reorder_level", nullable = false)
    private BigDecimal reorderLevel;

    @Column(name = "unit_cost", nullable = false)
    private BigDecimal unitCost = BigDecimal.ZERO;

    protected Ingredient() {
    }

    public Ingredient(Long branchId, String name, String unit, BigDecimal stockQty, BigDecimal reorderLevel) {
        this.branchId = branchId;
        this.name = name;
        this.unit = unit;
        this.stockQty = stockQty;
        this.reorderLevel = reorderLevel;
        this.unitCost = BigDecimal.ZERO;
    }

    /** Trừ tồn — BR: không cho âm kho. */
    public void deduct(BigDecimal qty) {
        if (qty.signum() <= 0) {
            throw new BusinessRuleViolationException("Deduction quantity must be positive");
        }
        if (stockQty.compareTo(qty) < 0) {
            throw new BusinessRuleViolationException("Insufficient inventory");
        }
        stockQty = stockQty.subtract(qty);
    }

    public void addStock(BigDecimal qty) {
        if (qty.signum() <= 0) {
            throw new BusinessRuleViolationException("Stock quantity must be positive");
        }
        stockQty = stockQty.add(qty);
    }

    // Setters for update operations
    public void setName(String name) {
        this.name = name;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public void setStockQty(BigDecimal stockQty) {
        this.stockQty = stockQty;
    }

    public void setReorderLevel(BigDecimal reorderLevel) {
        this.reorderLevel = reorderLevel;
    }

    public Long getBranchId() {
        return branchId;
    }

    public String getName() {
        return name;
    }

    public String getUnit() {
        return unit;
    }

    public BigDecimal getStockQty() {
        return stockQty;
    }

    public BigDecimal getReorderLevel() {
        return reorderLevel;
    }

    public void setUnitCost(BigDecimal cost) {
        if (cost == null || cost.signum() < 0) {
            throw new BusinessRuleViolationException("Unit cost cannot be negative");
        }
        unitCost = cost;
    }

    public BigDecimal getUnitCost() {
        return unitCost == null ? BigDecimal.ZERO : unitCost;
    }
}
