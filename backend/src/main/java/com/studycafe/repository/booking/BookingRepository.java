package com.studycafe.repository.booking;

import com.studycafe.domain.booking.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByTableId(Long tableId);

    List<Booking> findByCustomerId(Long customerId);

    List<Booking> findByStatusIn(Collection<BookingStatus> statuses);
}
