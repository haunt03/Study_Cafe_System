package com.studycafe.mapper.ordering;

import com.studycafe.domain.ordering.OrderItem;
import com.studycafe.domain.ordering.OrderTicket;
import com.studycafe.domain.ordering.Payment;
import com.studycafe.dto.ordering.response.OrderItemResponse;
import com.studycafe.dto.ordering.response.OrderTicketResponse;
import com.studycafe.dto.ordering.response.PaymentResponse;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class OrderMapper {

    public OrderTicketResponse toResponse(OrderTicket order) {
        return new OrderTicketResponse(
                order.getId(),
                order.getVisitId(),
                order.getBranchId(),
                order.getCreatedByStaffId(),
                order.getStatus().name(),
                order.getCreatedAt()
        );
    }

    public List<OrderTicketResponse> toOrderResponseList(List<OrderTicket> orders) {
        return orders.stream().map(this::toResponse).toList();
    }

    public OrderItemResponse toResponse(OrderItem item) {
        return new OrderItemResponse(
                item.getId(),
                item.getOrderId(),
                item.getMenuItemId(),
                item.getQuantity(),
                item.getUnitPrice()
        );
    }

    public PaymentResponse toResponse(Payment payment) {
        return new PaymentResponse(
                payment.getId(),
                payment.getVisitId(),
                payment.getBookingId(),
                payment.getAmount(),
                payment.getMethod(),
                payment.getStatus(),
                payment.getKind(),
                payment.getPaidAt()
        );
    }
}
