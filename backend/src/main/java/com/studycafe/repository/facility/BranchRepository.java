package com.studycafe.repository.facility;

import com.studycafe.domain.facility.Branch;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BranchRepository extends JpaRepository<Branch, Long> {
}
