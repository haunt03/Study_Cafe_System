package com.studycafe.mapper.inventory;

import com.studycafe.domain.inventory.Ingredient;
import com.studycafe.domain.inventory.InventoryTransaction;
import com.studycafe.domain.inventory.RecipeLine;
import com.studycafe.dto.inventory.response.IngredientResponse;
import com.studycafe.dto.inventory.response.InventoryTransactionResponse;
import com.studycafe.dto.inventory.response.RecipeLineResponse;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class InventoryMapper {

    public IngredientResponse toResponse(Ingredient ingredient) {
        return new IngredientResponse(
                ingredient.getId(),
                ingredient.getBranchId(),
                ingredient.getName(),
                ingredient.getUnit(),
                ingredient.getStockQty(),
                ingredient.getReorderLevel(),
                ingredient.getUnitCost()
        );
    }

    public List<IngredientResponse> toIngredientResponseList(List<Ingredient> ingredients) {
        return ingredients.stream().map(this::toResponse).toList();
    }

    public RecipeLineResponse toResponse(RecipeLine line) {
        return new RecipeLineResponse(
                line.getId(),
                line.getMenuItemId(),
                line.getIngredientId(),
                line.getQty()
        );
    }

    public List<RecipeLineResponse> toRecipeResponseList(List<RecipeLine> lines) {
        return lines.stream().map(this::toResponse).toList();
    }

    public InventoryTransactionResponse toResponse(InventoryTransaction transaction) {
        return new InventoryTransactionResponse(
                transaction.getId(),
                transaction.getIngredientId(),
                transaction.getType(),
                transaction.getQty(),
                transaction.getRefType(),
                transaction.getRefId(),
                transaction.getCreatedAt()
        );
    }

    public List<InventoryTransactionResponse> toTransactionResponseList(
            List<InventoryTransaction> transactions
    ) {
        return transactions.stream().map(this::toResponse).toList();
    }
}
