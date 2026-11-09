package com.studycafe.domain.inventory;

import com.studycafe.domain.shared.BaseAggregate;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "inventory_tx")
public class InventoryTransaction extends BaseAggregate {

    @Column(name = "ingredient_id", nullable = false)
    private Long ingredientId;

    @Column(nullable = false)
    private String type;

    @Column(nullable = false)
    private BigDecimal qty;

    @Column(name = "ref_type")
    private String refType;

    @Column(name = "ref_id")
    private Long refId;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    /** Giá vốn đơn vị tại thời điểm xuất kho — dùng tính lợi nhuận. */
    @Column(name = "unit_cost", nullable = false)
    private BigDecimal unitCost;

    protected InventoryTransaction() {
    }

    public InventoryTransaction(Long ingredientId, String type, BigDecimal qty, String refType, Long refId) {
        this.ingredientId = ingredientId;
        this.type = type;
        this.qty = qty;
        this.refType = refType;
        this.refId = refId;
        this.unitCost = BigDecimal.ZERO;
        createdAt = LocalDateTime.now();
    }

    public InventoryTransaction(Long ingredientId, String type, BigDecimal qty, String refType, Long refId, BigDecimal unitCost) {
        this(ingredientId, type, qty, refType, refId);
        this.unitCost = unitCost == null ? BigDecimal.ZERO : unitCost;
    }

    public Long getIngredientId() {
        return ingredientId;
    }

    public String getType() {
        return type;
    }

    public BigDecimal getQty() {
        return qty;
    }

    public String getRefType() {
        return refType;
    }

    public Long getRefId() {
        return refId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public BigDecimal getUnitCost() {
        return unitCost == null ? BigDecimal.ZERO : unitCost;
    }
}
