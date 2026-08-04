package com.studycafe.mapper.catalog;

import com.studycafe.domain.catalog.MenuCategory;
import com.studycafe.domain.catalog.MenuItem;
import com.studycafe.dto.catalog.response.MenuCategoryResponse;
import com.studycafe.dto.catalog.response.MenuItemResponse;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CatalogMapper {

    public MenuCategoryResponse toResponse(MenuCategory category) {
        return new MenuCategoryResponse(
                category.getId(),
                category.getBranchId(),
                category.getName(),
                category.getSortOrder()
        );
    }

    public List<MenuCategoryResponse> toCategoryResponseList(List<MenuCategory> categories) {
        return categories.stream().map(this::toResponse).toList();
    }

    public MenuItemResponse toResponse(MenuItem item) {
        return new MenuItemResponse(
                item.getId(),
                item.getCategoryId(),
                item.getBranchId(),
                item.getName(),
                item.getPrice(),
                item.isSoldOut(),
                item.isActive()
        );
    }

    public List<MenuItemResponse> toItemResponseList(List<MenuItem> items) {
        return items.stream().map(this::toResponse).toList();
    }
}
