package com.studycafe.repository.ordering;

import com.studycafe.domain.ordering.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
}
