package com.studycafe.repository.ordering;

import com.studycafe.domain.ordering.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface OrderRepository extends JpaRepository<OrderTicket, Long> {
    List<OrderTicket> findByVisitId(Long visitId);

    List<OrderTicket> findByVisitIdAndStatus(Long visitId, OrderStatus status);
}
