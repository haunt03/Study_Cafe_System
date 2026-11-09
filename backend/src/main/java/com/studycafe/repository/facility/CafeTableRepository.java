package com.studycafe.repository.facility;

import com.studycafe.domain.facility.CafeTable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CafeTableRepository extends JpaRepository<CafeTable, Long> {
    Optional<CafeTable> findByBranchIdAndCode(Long branchId, String code);

    boolean existsByAreaId(Long areaId);

    long countByAreaId(Long areaId);
}
