package com.studycafe.domain.booking;

import com.studycafe.domain.shared.BaseAggregate;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.math.BigDecimal;

/** Món gắn với booking: món trong combo (giá 0) hoặc món khách tự chọn. */
@Entity
@Table(name = "booking_menu")
public class BookingMenuLine extends BaseAggregate {

    @Column(name = "booking_id", nullable = false)
    private Long bookingId;

    @Column(name = "menu_item_id", nullable = false)
    private Long menuItemId;

    @Column(name = "unit_price", nullable = false)
    private BigDecimal unitPrice;

    @Column(nullable = false)
    private boolean included;

    protected BookingMenuLine() {
    }

    public BookingMenuLine(Long bookingId, Long menuItemId, BigDecimal unitPrice, boolean included) {
        this.bookingId = bookingId;
        this.menuItemId = menuItemId;
        this.unitPrice = unitPrice;
        this.included = included;
    }

    public Long getBookingId() {
        return bookingId;
    }

    public Long getMenuItemId() {
        return menuItemId;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public boolean isIncluded() {
        return included;
    }
}
