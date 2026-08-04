package com.studycafe.repository.inventory;

import com.studycafe.domain.inventory.RecipeLine;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface RecipeLineRepository extends JpaRepository<RecipeLine, Long> {
    List<RecipeLine> findByMenuItemId(Long menuItemId);
}
