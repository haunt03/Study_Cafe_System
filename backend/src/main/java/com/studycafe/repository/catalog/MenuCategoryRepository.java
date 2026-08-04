package com.studycafe.repository.catalog;

import com.studycafe.domain.catalog.MenuCategory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MenuCategoryRepository extends JpaRepository<MenuCategory, Long> {
}
