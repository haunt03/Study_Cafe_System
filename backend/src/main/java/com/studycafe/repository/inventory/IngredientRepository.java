package com.studycafe.repository.inventory;

import com.studycafe.domain.inventory.Ingredient;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IngredientRepository extends JpaRepository<Ingredient, Long> {
}
