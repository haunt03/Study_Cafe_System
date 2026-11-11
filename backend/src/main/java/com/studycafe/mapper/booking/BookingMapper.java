package com.studycafe.mapper.booking;

import com.studycafe.domain.booking.Booking;
import com.studycafe.dto.booking.response.BookingResponse;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class BookingMapper {

    public BookingResponse toResponse(Booking booking) {
        return new BookingResponse(
                booking.getId(),
                booking.getBranchId(),
                booking.getTableId(),
                booking.getCustomerId(),
                booking.getStartAt(),
                booking.getEndAt(),
                booking.getStatus().name(),
                booking.isPrepaid(),
                booking.getComboId()
        );
    }

    public List<BookingResponse> toResponseList(List<Booking> bookings) {
        return bookings.stream().map(this::toResponse).toList();
    }
}
