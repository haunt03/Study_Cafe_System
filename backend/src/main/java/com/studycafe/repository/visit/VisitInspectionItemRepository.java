package com.studycafe.repository.visit;

import com.studycafe.domain.visit.VisitInspectionItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VisitInspectionItemRepository extends JpaRepository<VisitInspectionItem, Long> {

    List<VisitInspectionItem> findByInspectionId(Long inspectionId);
}
