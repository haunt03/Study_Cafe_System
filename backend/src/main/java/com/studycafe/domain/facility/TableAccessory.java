package com.studycafe.domain.facility;

import com.studycafe.domain.shared.BaseAggregate;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

/** Phụ kiện đi kèm bàn (đèn, ổ điện…). */
@Entity
@Table(name = "table_accessory")
public class TableAccessory extends BaseAggregate {

    @Column(name = "table_id", nullable = false)
    private Long tableId;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AccessoryKind kind;

    protected TableAccessory() {
    }

    public TableAccessory(Long tableId, String name, AccessoryKind kind) {
        this.tableId = tableId;
        this.name = name;
        this.kind = kind;
    }

    public Long getTableId() {
        return tableId;
    }

    public String getName() {
        return name;
    }

    public AccessoryKind getKind() {
        return kind;
    }
}
