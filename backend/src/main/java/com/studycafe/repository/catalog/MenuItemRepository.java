package com.studycafe.repository.catalog;

import com.studycafe.domain.catalog.MenuItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {
}
