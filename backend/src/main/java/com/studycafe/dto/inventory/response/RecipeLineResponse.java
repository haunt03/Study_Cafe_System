package com.studycafe.dto.inventory.response;

import java.math.BigDecimal;

public record RecipeLineResponse(Long id, Long menuItemId, Long ingredientId, BigDecimal qty) {
}
