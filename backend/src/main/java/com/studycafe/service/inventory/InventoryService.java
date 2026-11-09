package com.studycafe.service.inventory;

import com.studycafe.domain.inventory.Ingredient;
import com.studycafe.domain.inventory.InventoryTransaction;
import com.studycafe.domain.inventory.RecipeLine;
import com.studycafe.dto.inventory.request.IngredientRequest;
import com.studycafe.dto.inventory.request.RecipeRequest;
import com.studycafe.dto.inventory.request.StockRequest;
import com.studycafe.exception.BusinessRuleViolationException;
import com.studycafe.repository.inventory.IngredientRepository;
import com.studycafe.repository.inventory.InventoryTransactionRepository;
import com.studycafe.repository.inventory.RecipeLineRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Kho nguyên liệu — BOM, nhập kho, lịch sử giao dịch. */
@Service
@Transactional
public class InventoryService {

    private final IngredientRepository ingredients;
    private final RecipeLineRepository recipes;
    private final InventoryTransactionRepository transactions;

    public InventoryService(
            IngredientRepository ingredients,
            RecipeLineRepository recipes,
            InventoryTransactionRepository transactions
    ) {
        this.ingredients = ingredients;
        this.recipes = recipes;
        this.transactions = transactions;
    }

    public List<Ingredient> listIngredients() {
        return ingredients.findAll();
    }

    public Ingredient createIngredient(IngredientRequest request) {
        return ingredients.save(new Ingredient(
                request.branchId(),
                request.name(),
                request.unit(),
                request.stockQty(),
                request.reorderLevel()
        ));
    }

    /** Nhập kho thủ công — ghi inventory_tx IN. */
    public Ingredient addStock(Long id, StockRequest request) {
        Ingredient ingredient = ingredients.findById(id).orElseThrow();
        ingredient.addStock(request.qty());
        transactions.save(new InventoryTransaction(id, "IN", request.qty(), "MANUAL", null));
        return ingredient;
    }

    /** Cập nhật giá vốn đơn vị. Lần xuất kho sau ghi nhận vào lợi nhuận. */
    public Ingredient updateCost(Long id, java.math.BigDecimal unitCost) {
        Ingredient ingredient = ingredients.findById(id)
                .orElseThrow(() -> new BusinessRuleViolationException("Ingredient not found"));
        ingredient.setUnitCost(unitCost);
        return ingredient;
    }

    /** BOM của một món. */
    public List<RecipeLine> getRecipe(Long menuItemId) {
        return recipes.findByMenuItemId(menuItemId);
    }

    /** Thay thế toàn bộ BOM món. */
    public List<RecipeLine> setRecipe(Long menuItemId, List<RecipeRequest> request) {
        recipes.findByMenuItemId(menuItemId).forEach(recipes::delete);
        return request.stream()
                .map(line -> recipes.save(new RecipeLine(menuItemId, line.ingredientId(), line.qty())))
                .toList();
    }

    public List<InventoryTransaction> listTransactions() {
        return transactions.findAll();
    }
}
