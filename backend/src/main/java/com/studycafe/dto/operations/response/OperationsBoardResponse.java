package com.studycafe.dto.operations.response;

import com.studycafe.dto.booking.response.BookingResponse;
import com.studycafe.dto.visit.response.VisitResponse;

import java.util.List;

/** Bảng vận hành: đơn chưa tới giờ / đang ngồi / đã xong. */
public record OperationsBoardResponse(
        List<BookingResponse> upcoming,
        List<VisitResponse> inProgress,
        List<VisitResponse> completed
) {
}
