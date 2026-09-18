package com.studycafe.service.catalog;

import com.studycafe.domain.catalog.MenuCategory;
import com.studycafe.domain.catalog.MenuItem;
import com.studycafe.dto.catalog.request.CategoryRequest;
import com.studycafe.dto.catalog.request.ItemRequest;
import com.studycafe.exception.BusinessRuleViolationException;
import com.studycafe.repository.catalog.MenuCategoryRepository;
import com.studycafe.repository.catalog.MenuItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Quản lý menu — danh mục và món. */
@Service
@Transactional
public class CatalogService {

    private final MenuCategoryRepository categories;
    private final MenuItemRepository items;

    public CatalogService(MenuCategoryRepository categories, MenuItemRepository items) {
        this.categories = categories;
        this.items = items;
    }

    public List<MenuCategory> listCategories() {
        return categories.findAll();
    }

    public MenuCategory createCategory(CategoryRequest request) {
        return categories.save(new MenuCategory(
                request.branchId(),
                request.name(),
                request.sortOrder()
        ));
    }

    public MenuCategory updateCategory(Long id, CategoryRequest request) {
        MenuCategory category = categories.findById(id).orElseThrow();
        category.update(request.name(), request.sortOrder());
        return category;
    }

    public List<MenuItem> listItems() {
        return items.findAll();
    }

    public MenuItem createItem(ItemRequest request) {
        return items.save(new MenuItem(
                request.categoryId(),
                request.branchId(),
                request.name(),
                request.price()
        ));
    }

    public MenuItem updateItem(Long id, ItemRequest request) {
        MenuItem item = items.findById(id).orElseThrow();
        item.update(request.name(), request.price(), request.soldOut(), request.active());
        return item;
    }

    public void deleteItem(Long id) {
        MenuItem item = items.findById(id)
                .orElseThrow(() -> new BusinessRuleViolationException("Menu item not found"));
        items.delete(item);
    }
}
