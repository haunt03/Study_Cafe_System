package com.studycafe.repository.visit;

import com.studycafe.domain.visit.VisitInspection;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VisitInspectionRepository extends JpaRepository<VisitInspection, Long> {

    Optional<VisitInspection> findByVisitId(Long visitId);

    boolean existsByVisitId(Long visitId);
}
