package com.studycafe.service.booking;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Hết hạn booking quá 15 phút sau giờ bắt đầu mà chưa check-in. */
@Component
public class BookingExpiryJob {

    private final BookingService bookings;

    public BookingExpiryJob(BookingService bookings) {
        this.bookings = bookings;
    }

    @Scheduled(fixedDelay = 60_000)
    public void run() {
        bookings.expireDue();
    }
}
