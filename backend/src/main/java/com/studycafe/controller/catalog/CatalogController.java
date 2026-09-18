package com.studycafe.controller.catalog;

import com.studycafe.dto.catalog.request.CategoryRequest;
import com.studycafe.dto.catalog.request.ItemRequest;
import com.studycafe.dto.catalog.response.MenuCategoryResponse;
import com.studycafe.dto.catalog.response.MenuItemResponse;
import com.studycafe.mapper.catalog.CatalogMapper;
import com.studycafe.service.catalog.CatalogService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/menu")
public class CatalogController {

    private final CatalogService service;
    private final CatalogMapper mapper;

    public CatalogController(CatalogService service, CatalogMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @GetMapping("/categories")
    public List<MenuCategoryResponse> categories() {
        return mapper.toCategoryResponseList(service.listCategories());
    }

    @PostMapping("/categories")
    public MenuCategoryResponse createCategory(@RequestBody CategoryRequest request) {
        return mapper.toResponse(service.createCategory(request));
    }

    @PutMapping("/categories/{id}")
    public MenuCategoryResponse updateCategory(@PathVariable Long id, @RequestBody CategoryRequest request) {
        return mapper.toResponse(service.updateCategory(id, request));
    }

    @GetMapping("/items")
    public List<MenuItemResponse> items() {
        return mapper.toItemResponseList(service.listItems());
    }

    @PostMapping("/items")
    public MenuItemResponse createItem(@RequestBody ItemRequest request) {
        return mapper.toResponse(service.createItem(request));
    }

    @PutMapping("/items/{id}")
    public MenuItemResponse updateItem(@PathVariable Long id, @RequestBody ItemRequest request) {
        return mapper.toResponse(service.updateItem(id, request));
    }

    @DeleteMapping("/items/{id}")
    public void deleteItem(@PathVariable Long id) {
        service.deleteItem(id);
    }
}
