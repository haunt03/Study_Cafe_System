package com.studycafe.dto.operations.response;

import com.studycafe.dto.booking.response.BookingResponse;
import com.studycafe.dto.facility.response.CafeTableResponse;
import com.studycafe.dto.identity.response.UserResponse;
import com.studycafe.dto.visit.response.VisitResponse;

public record BookingDetailResponse(
        BookingResponse booking,
        CafeTableResponse table,
        UserResponse customer,
        VisitResponse visit
) {
}
