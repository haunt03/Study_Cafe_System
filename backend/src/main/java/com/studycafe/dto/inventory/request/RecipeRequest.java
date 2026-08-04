package com.studycafe.dto.inventory.request;

import java.math.BigDecimal;

public record RecipeRequest(Long ingredientId, BigDecimal qty) {
}
