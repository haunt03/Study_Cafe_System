package com.studycafe.dto.operations.response;

import com.studycafe.dto.booking.response.BookingResponse;
import com.studycafe.dto.facility.response.CafeTableResponse;
import com.studycafe.dto.identity.response.UserResponse;
import com.studycafe.dto.ordering.response.PaymentResponse;
import com.studycafe.dto.visit.response.InspectionResponse;
import com.studycafe.dto.visit.response.VisitResponse;

import java.util.List;

public record VisitDetailResponse(
        VisitResponse visit,
        BookingResponse booking,
        CafeTableResponse table,
        UserResponse customer,
        List<OrderTicketDetailResponse> orders,
        List<PaymentResponse> payments,
        InspectionResponse inspection
) {
}
