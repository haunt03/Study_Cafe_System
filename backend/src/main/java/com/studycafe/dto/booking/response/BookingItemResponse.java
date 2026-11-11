package com.studycafe.dto.booking.response;

import java.math.BigDecimal;

public record BookingItemResponse(String name, BigDecimal price, boolean included) {
}
