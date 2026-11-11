package com.studycafe.repository.booking;

import com.studycafe.domain.booking.StudyCombo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StudyComboRepository extends JpaRepository<StudyCombo, Long> {
    List<StudyCombo> findByBranchIdAndActiveTrue(Long branchId);
}
