package com.studycafe.domain.inventory;

import com.studycafe.domain.shared.BaseAggregate;
import jakarta.persistence.*;
import java.math.*;

@Entity
@Table(name = "recipe_line")
public class RecipeLine extends BaseAggregate {
    @Column(name = "menu_item_id", nullable = false)
    private Long menuItemId;
    @Column(name = "ingredient_id", nullable = false)
    private Long ingredientId;
    @Column(nullable = false)
    private BigDecimal qty;

    protected RecipeLine() {
    }

    public RecipeLine(Long menuItemId, Long ingredientId, BigDecimal qty) {
        this.menuItemId = menuItemId;
        this.ingredientId = ingredientId;
        this.qty = qty;
    }

    public Long getMenuItemId() {
        return menuItemId;
    }

    public Long getIngredientId() {
        return ingredientId;
    }

    public BigDecimal getQty() {
        return qty;
    }
}
