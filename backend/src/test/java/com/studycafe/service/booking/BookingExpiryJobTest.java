package com.studycafe.service.booking;

import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class BookingExpiryJobTest {

    @Test
    void runExpiresDueBookings() {
        BookingService bookings = mock(BookingService.class);
        new BookingExpiryJob(bookings).run();
        verify(bookings).expireDue();
    }
}
