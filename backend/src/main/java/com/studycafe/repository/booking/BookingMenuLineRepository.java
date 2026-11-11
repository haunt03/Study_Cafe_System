package com.studycafe.repository.booking;

import com.studycafe.domain.booking.BookingMenuLine;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookingMenuLineRepository extends JpaRepository<BookingMenuLine, Long> {
    List<BookingMenuLine> findByBookingId(Long bookingId);
}
