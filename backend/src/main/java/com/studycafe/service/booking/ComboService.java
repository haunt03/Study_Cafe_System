package com.studycafe.service.booking;

import com.studycafe.domain.booking.StudyCombo;
import com.studycafe.domain.catalog.MenuItem;
import com.studycafe.dto.booking.response.ComboOptionResponse;
import com.studycafe.dto.booking.response.ComboResponse;
import com.studycafe.repository.booking.StudyComboOptionRepository;
import com.studycafe.repository.booking.StudyComboRepository;
import com.studycafe.repository.catalog.MenuItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Danh sách combo khách có thể chọn khi đặt chỗ. */
@Service
@Transactional(readOnly = true)
public class ComboService {

    private final StudyComboRepository combos;
    private final StudyComboOptionRepository options;
    private final MenuItemRepository menuItems;

    public ComboService(
            StudyComboRepository combos,
            StudyComboOptionRepository options,
            MenuItemRepository menuItems
    ) {
        this.combos = combos;
        this.options = options;
        this.menuItems = menuItems;
    }

    public List<ComboResponse> list(Long branchId) {
        return combos.findByBranchIdAndActiveTrue(branchId).stream().map(this::toResponse).toList();
    }

    private ComboResponse toResponse(StudyCombo combo) {
        List<ComboOptionResponse> choices = options.findByComboId(combo.getId()).stream()
                .map(option -> menuItems.findById(option.getMenuItemId()).orElse(null))
                .filter(item -> item != null && item.isActive() && !item.isSoldOut())
                .map(this::option)
                .toList();
        return new ComboResponse(
                combo.getId(),
                combo.getBranchId(),
                combo.getName(),
                combo.getPrice(),
                combo.getDurationMinutes(),
                choices
        );
    }

    private ComboOptionResponse option(MenuItem item) {
        return new ComboOptionResponse(item.getId(), item.getName(), item.getPrice());
    }
}
