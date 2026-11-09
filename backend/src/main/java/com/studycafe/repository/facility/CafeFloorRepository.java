package com.studycafe.repository.facility;

import com.studycafe.domain.facility.CafeFloor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CafeFloorRepository extends JpaRepository<CafeFloor, Long> {

    List<CafeFloor> findByBranchIdOrderBySortOrderAsc(Long branchId);

    List<CafeFloor> findAllByOrderBySortOrderAsc();
}
