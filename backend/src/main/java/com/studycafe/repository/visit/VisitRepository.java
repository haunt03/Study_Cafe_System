package com.studycafe.repository.visit;

import com.studycafe.domain.visit.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface VisitRepository extends JpaRepository<Visit, Long> {
    boolean existsByTableIdAndStatus(Long tableId, VisitStatus status);

    Optional<Visit> findByTableIdAndStatus(Long tableId, VisitStatus status);

    List<Visit> findByStatus(VisitStatus status);

    List<Visit> findByStatusAndCheckedOutAtGreaterThanEqual(VisitStatus status, java.time.LocalDateTime from);

    Optional<Visit> findByBookingId(Long bookingId);
}
