package com.studycafe.controller.ordering;

import com.studycafe.dto.ordering.request.AddOrderItemRequest;
import com.studycafe.dto.ordering.request.CreateOrderRequest;
import com.studycafe.dto.ordering.request.PayRequest;
import com.studycafe.dto.ordering.response.OrderItemResponse;
import com.studycafe.dto.ordering.response.OrderTicketResponse;
import com.studycafe.dto.ordering.response.PaymentResponse;
import com.studycafe.dto.ordering.response.VisitBillResponse;
import com.studycafe.mapper.ordering.OrderMapper;
import com.studycafe.service.ordering.OrderService;
import com.studycafe.service.ordering.PaymentService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class OrderController {

    private final OrderService orders;
    private final PaymentService payments;
    private final OrderMapper mapper;

    public OrderController(OrderService orders, PaymentService payments, OrderMapper mapper) {
        this.orders = orders;
        this.payments = payments;
        this.mapper = mapper;
    }

    @PostMapping("/orders")
    public OrderTicketResponse create(@RequestBody CreateOrderRequest request) {
        return mapper.toResponse(orders.create(request.visitId(), request.branchId(), request.staffId()));
    }

    @PostMapping("/orders/{id}/items")
    public OrderItemResponse addItem(@PathVariable Long id, @RequestBody AddOrderItemRequest request) {
        return mapper.toResponse(orders.addItem(id, request.menuItemId(), request.quantity()));
    }

    @PostMapping("/orders/{id}/confirm")
    public OrderTicketResponse confirm(@PathVariable Long id) {
        return mapper.toResponse(orders.confirm(id));
    }

    @GetMapping("/visits/{visitId}/orders")
    public List<OrderTicketResponse> list(@PathVariable Long visitId) {
        return mapper.toOrderResponseList(orders.listByVisit(visitId));
    }

    @GetMapping("/visits/{visitId}/bill")
    public VisitBillResponse bill(@PathVariable Long visitId) {
        return payments.preview(visitId);
    }

    @PostMapping("/payments/visits/{visitId}")
    public PaymentResponse pay(@PathVariable Long visitId, @RequestBody PayRequest request) {
        return mapper.toResponse(payments.payVisit(visitId, request.method()));
    }
}
