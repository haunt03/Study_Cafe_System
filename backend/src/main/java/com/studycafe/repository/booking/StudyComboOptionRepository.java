package com.studycafe.repository.booking;

import com.studycafe.domain.booking.StudyComboOption;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StudyComboOptionRepository extends JpaRepository<StudyComboOption, Long> {
    List<StudyComboOption> findByComboId(Long comboId);
}
