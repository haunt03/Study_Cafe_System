package com.studycafe.controller.inventory;

import com.studycafe.dto.inventory.request.CostRequest;
import com.studycafe.dto.inventory.request.IngredientRequest;
import com.studycafe.dto.inventory.request.RecipeRequest;
import com.studycafe.dto.inventory.request.StockRequest;
import com.studycafe.dto.inventory.response.IngredientResponse;
import com.studycafe.dto.inventory.response.InventoryTransactionResponse;
import com.studycafe.dto.inventory.response.RecipeLineResponse;
import com.studycafe.mapper.inventory.InventoryMapper;
import com.studycafe.service.inventory.InventoryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/inventory")
public class InventoryController {

    private final InventoryService service;
    private final InventoryMapper mapper;

    public InventoryController(InventoryService service, InventoryMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @GetMapping("/ingredients")
    public List<IngredientResponse> ingredients() {
        return mapper.toIngredientResponseList(service.listIngredients());
    }

    @PostMapping("/ingredients")
    public IngredientResponse createIngredient(@RequestBody IngredientRequest request) {
        return mapper.toResponse(service.createIngredient(request));
    }

    @PutMapping("/ingredients/{id}")
    public IngredientResponse updateIngredient(@PathVariable Long id, @RequestBody IngredientRequest request) {
        return mapper.toResponse(service.updateIngredient(id, request));
    }

    @PostMapping("/ingredients/{id}/stock")
    public IngredientResponse addStock(@PathVariable Long id, @RequestBody StockRequest request) {
        return mapper.toResponse(service.addStock(id, request));
    }

    @PutMapping("/ingredients/{id}/cost")
    public IngredientResponse updateCost(@PathVariable Long id, @RequestBody CostRequest request) {
        return mapper.toResponse(service.updateCost(id, request.unitCost()));
    }

    @PostMapping("/ingredients/{id}/reduce")
    public IngredientResponse reduceStock(@PathVariable Long id, @RequestBody StockRequest request) {
        return mapper.toResponse(service.reduceStock(id, request));
    }

    @GetMapping("/recipes/{menuItemId}")
    public List<RecipeLineResponse> recipe(@PathVariable Long menuItemId) {
        return mapper.toRecipeResponseList(service.getRecipe(menuItemId));
    }

    @PutMapping("/recipes/{menuItemId}")
    public List<RecipeLineResponse> setRecipe(
            @PathVariable Long menuItemId,
            @RequestBody List<RecipeRequest> request
    ) {
        return mapper.toRecipeResponseList(service.setRecipe(menuItemId, request));
    }

    @GetMapping("/transactions")
    public List<InventoryTransactionResponse> transactions() {
        return mapper.toTransactionResponseList(service.listTransactions());
    }
}
