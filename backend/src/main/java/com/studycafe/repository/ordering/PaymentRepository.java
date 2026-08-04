package com.studycafe.repository.ordering;

import com.studycafe.domain.ordering.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
}
