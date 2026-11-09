package com.studycafe.dto.operations.response;

import com.studycafe.dto.ordering.response.OrderTicketResponse;

import java.util.List;

public record OrderTicketDetailResponse(
        OrderTicketResponse order,
        List<OrderLineDetailResponse> items
) {
}
