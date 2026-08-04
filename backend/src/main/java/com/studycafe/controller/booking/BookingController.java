package com.studycafe.controller.booking;

import com.studycafe.dto.booking.request.CreateBookingRequest;
import com.studycafe.dto.booking.response.BookingResponse;
import com.studycafe.dto.booking.response.ExpiredResponse;
import com.studycafe.mapper.booking.BookingMapper;
import com.studycafe.service.booking.BookingService;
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

    public BookingController(BookingService service, BookingMapper mapper) {
        this.service = service;
        this.mapper = mapper;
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

    @PostMapping("/{id}/cancel")
    public BookingResponse cancel(@PathVariable Long id) {
        return mapper.toResponse(service.cancel(id));
    }

    @PostMapping("/expire")
    public ExpiredResponse expire() {
        return new ExpiredResponse(service.expireDue());
    }
}
