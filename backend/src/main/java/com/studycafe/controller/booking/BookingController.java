package com.studycafe.controller.booking;

import com.studycafe.dto.booking.request.CreateBookingRequest;
import com.studycafe.dto.booking.response.BookingResponse;
import com.studycafe.dto.booking.response.ExpiredResponse;
import com.studycafe.dto.operations.response.BookingDetailResponse;
import com.studycafe.mapper.booking.BookingMapper;
import com.studycafe.service.booking.BookingService;
import com.studycafe.service.operations.TicketDetailService;
import com.studycafe.dto.ordering.request.PayRequest;
import com.studycafe.dto.ordering.response.PaymentResponse;
import com.studycafe.mapper.ordering.OrderMapper;
import com.studycafe.service.ordering.PaymentService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/bookings")
public class BookingController {

    private final BookingService service;
    private final BookingMapper mapper;
    private final TicketDetailService ticketDetail;
    private final PaymentService payments;
    private final OrderMapper orderMapper;

    public BookingController(
            BookingService service,
            BookingMapper mapper,
            TicketDetailService ticketDetail,
            PaymentService payments,
            OrderMapper orderMapper
    ) {
        this.service = service;
        this.mapper = mapper;
        this.ticketDetail = ticketDetail;
        this.payments = payments;
        this.orderMapper = orderMapper;
    }

    @GetMapping
    public List<BookingResponse> list(@RequestParam(required = false) Long customerId) {
        if (customerId != null) {
            return mapper.toResponseList(service.listByCustomer(customerId));
        }
        return mapper.toResponseList(service.list());
    }

    @GetMapping("/{id}")
    public BookingResponse get(@PathVariable Long id) {
        return mapper.toResponse(service.required(id));
    }

    @GetMapping("/{id}/detail")
    public BookingDetailResponse detail(@PathVariable Long id) {
        return ticketDetail.bookingDetail(id);
    }

    @PostMapping
    public BookingResponse create(@RequestBody CreateBookingRequest request) {
        var booking = service.create(
                request.branchId(),
                request.tableId(),
                request.customerId(),
                request.startAt(),
                request.endAt()
        );
        return mapper.toResponse(booking);
    }

    @PostMapping("/{id}/confirm")
    public BookingResponse confirm(@PathVariable Long id) {
        return mapper.toResponse(service.confirm(id));
    }

    @PostMapping("/{id}/prepay")
    public PaymentResponse prepay(@PathVariable Long id, @RequestBody PayRequest request) {
        return orderMapper.toResponse(payments.prepayBooking(id, request.method()));
    }

    @PostMapping("/{id}/cancel")
    public BookingResponse cancel(@PathVariable Long id) {
        return mapper.toResponse(service.cancel(id));
    }

    @PostMapping("/expire")
    public ExpiredResponse expire() {
        return new ExpiredResponse(service.expireDue());
    }
}
