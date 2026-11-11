package com.studycafe.domain.booking;

import com.studycafe.domain.shared.BaseAggregate;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

/** Một món khách được chọn trong combo cố định. */
@Entity
@Table(name = "study_combo_option")
public class StudyComboOption extends BaseAggregate {

    @Column(name = "combo_id", nullable = false)
    private Long comboId;

    @Column(name = "menu_item_id", nullable = false)
    private Long menuItemId;

    protected StudyComboOption() {
    }

    public StudyComboOption(Long comboId, Long menuItemId) {
        this.comboId = comboId;
        this.menuItemId = menuItemId;
    }

    public Long getComboId() {
        return comboId;
    }

    public Long getMenuItemId() {
        return menuItemId;
    }
}
