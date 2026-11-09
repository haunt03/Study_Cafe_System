package com.studycafe.repository.ordering;

import com.studycafe.domain.ordering.*;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findByVisitId(Long visitId);

    List<Payment> findByBookingId(Long bookingId);
}
