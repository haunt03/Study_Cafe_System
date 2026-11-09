package com.studycafe.service.ordering;

import com.studycafe.domain.catalog.MenuItem;
import com.studycafe.domain.inventory.Ingredient;
import com.studycafe.domain.inventory.InventoryTransaction;
import com.studycafe.domain.ordering.OrderItem;
import com.studycafe.domain.ordering.OrderStatus;
import com.studycafe.domain.ordering.OrderTicket;
import com.studycafe.exception.BusinessRuleViolationException;
import com.studycafe.repository.catalog.MenuItemRepository;
import com.studycafe.repository.inventory.IngredientRepository;
import com.studycafe.repository.inventory.InventoryTransactionRepository;
import com.studycafe.repository.inventory.RecipeLineRepository;
import com.studycafe.repository.ordering.OrderItemRepository;
import com.studycafe.repository.ordering.OrderRepository;
import com.studycafe.repository.visit.VisitRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/** Nghiệp vụ order POS — tạo, thêm món, xác nhận (trừ BOM/tồn kho). */
@Service
@Transactional
public class OrderService {

    private final OrderRepository orders;
    private final OrderItemRepository items;
    private final MenuItemRepository menu;
    private final RecipeLineRepository recipes;
    private final IngredientRepository ingredients;
    private final InventoryTransactionRepository transactions;
    private final VisitRepository visits;

    public OrderService(
            OrderRepository orders,
            OrderItemRepository items,
            MenuItemRepository menu,
            RecipeLineRepository recipes,
            IngredientRepository ingredients,
            InventoryTransactionRepository transactions,
            VisitRepository visits
    ) {
        this.orders = orders;
        this.items = items;
        this.menu = menu;
        this.recipes = recipes;
        this.ingredients = ingredients;
        this.transactions = transactions;
        this.visits = visits;
    }

    /** Tạo phiếu order DRAFT gắn visit. */
    public OrderTicket create(Long visitId, Long branchId, Long staffId) {
        if (!visits.existsById(visitId)) {
            throw new BusinessRuleViolationException("Visit not found");
        }
        return orders.save(new OrderTicket(visitId, branchId, staffId));
    }

    /** Thêm dòng món — chỉ khi order còn DRAFT và món còn bán. */
    public OrderItem addItem(Long orderId, Long menuItemId, int quantity) {
        OrderTicket order = required(orderId);
        if (order.getStatus() != OrderStatus.DRAFT) {
            throw new BusinessRuleViolationException("Items can only be added to drafts");
        }
        MenuItem menuItem = menu.findById(menuItemId)
                .orElseThrow(() -> new BusinessRuleViolationException("Menu item not found"));
        if (menuItem.isSoldOut() || !menuItem.isActive()) {
            throw new BusinessRuleViolationException("Menu item is unavailable");
        }
        if (quantity <= 0) {
            throw new BusinessRuleViolationException("Quantity must be positive");
        }
        return items.save(new OrderItem(orderId, menuItemId, quantity, menuItem.getPrice()));
    }

    /**
     * Xác nhận order — trừ tồn theo BOM (recipe × số lượng món) và ghi inventory_tx OUT.
     * Mỗi dòng recipe: qty_ingredient × order_item.quantity.
     */
    public OrderTicket confirm(Long orderId) {
        OrderTicket order = required(orderId);
        for (OrderItem item : items.findByOrderId(orderId)) {
            recipes.findByMenuItemId(item.getMenuItemId()).forEach(line -> {
                BigDecimal deductQty = line.getQty().multiply(BigDecimal.valueOf(item.getQuantity()));
                Ingredient ingredient = ingredients.findById(line.getIngredientId())
                        .orElseThrow(() -> new BusinessRuleViolationException("Ingredient not found"));
                ingredient.deduct(deductQty);
                transactions.save(new InventoryTransaction(
                        line.getIngredientId(),
                        "OUT",
                        deductQty,
                        "ORDER",
                        orderId,
                        ingredient.getUnitCost()
                ));
            });
        }
        order.confirm();
        return order;
    }

    /** Order theo visit. */
    public List<OrderTicket> listByVisit(Long visitId) {
        return orders.findByVisitId(visitId);
    }

    public OrderTicket required(Long id) {
        return orders.findById(id).orElseThrow(() -> new BusinessRuleViolationException("Order not found"));
    }
}
