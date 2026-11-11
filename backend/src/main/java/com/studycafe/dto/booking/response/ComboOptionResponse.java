package com.studycafe.dto.booking.response;

import java.math.BigDecimal;

public record ComboOptionResponse(Long menuItemId, String name, BigDecimal price) {
}
