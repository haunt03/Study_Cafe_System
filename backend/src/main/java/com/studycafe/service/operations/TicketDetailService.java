package com.studycafe.service.operations;

import com.studycafe.domain.catalog.MenuItem;
import com.studycafe.domain.ordering.OrderItem;
import com.studycafe.domain.ordering.OrderTicket;
import com.studycafe.domain.visit.Visit;
import com.studycafe.dto.booking.response.BookingItemResponse;
import com.studycafe.dto.identity.response.UserResponse;
import com.studycafe.dto.operations.response.BookingDetailResponse;
import com.studycafe.dto.operations.response.OrderLineDetailResponse;
import com.studycafe.dto.operations.response.OrderTicketDetailResponse;
import com.studycafe.dto.operations.response.VisitDetailResponse;
import com.studycafe.exception.BusinessRuleViolationException;
import com.studycafe.mapper.booking.BookingMapper;
import com.studycafe.mapper.identity.UserMapper;
import com.studycafe.mapper.ordering.OrderMapper;
import com.studycafe.mapper.visit.VisitMapper;
import com.studycafe.repository.catalog.MenuItemRepository;
import com.studycafe.repository.identity.UserRepository;
import com.studycafe.repository.ordering.OrderItemRepository;
import com.studycafe.repository.ordering.OrderRepository;
import com.studycafe.repository.ordering.PaymentRepository;
import com.studycafe.repository.visit.VisitRepository;
import com.studycafe.service.booking.BookingService;
import com.studycafe.service.facility.FacilityService;
import com.studycafe.service.visit.InspectionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Chi tiết đơn: visit (POS) hoặc booking chưa check-in. */
@Service
@Transactional(readOnly = true)
public class TicketDetailService {

    private final VisitRepository visits;
    private final OrderRepository orders;
    private final OrderItemRepository orderItems;
    private final MenuItemRepository menu;
    private final PaymentRepository payments;
    private final UserRepository users;
    private final VisitMapper visitMapper;
    private final BookingMapper bookingMapper;
    private final UserMapper userMapper;
    private final OrderMapper orderMapper;
    private final BookingService bookings;
    private final FacilityService facilities;
    private final InspectionService inspections;

    public TicketDetailService(
            VisitRepository visits,
            OrderRepository orders,
            OrderItemRepository orderItems,
            MenuItemRepository menu,
            PaymentRepository payments,
            UserRepository users,
            VisitMapper visitMapper,
            BookingMapper bookingMapper,
            UserMapper userMapper,
            OrderMapper orderMapper,
            BookingService bookings,
            FacilityService facilities,
            InspectionService inspections
    ) {
        this.visits = visits;
        this.orders = orders;
        this.orderItems = orderItems;
        this.menu = menu;
        this.payments = payments;
        this.users = users;
        this.visitMapper = visitMapper;
        this.bookingMapper = bookingMapper;
        this.userMapper = userMapper;
        this.orderMapper = orderMapper;
        this.bookings = bookings;
        this.facilities = facilities;
        this.inspections = inspections;
    }

    public VisitDetailResponse visitDetail(Long visitId) {
        Visit visit = visits.findById(visitId)
                .orElseThrow(() -> new BusinessRuleViolationException("Visit not found"));
        var booking = visit.getBookingId() == null
                ? null
                : bookingMapper.toResponse(bookings.required(visit.getBookingId()));
        return new VisitDetailResponse(
                visitMapper.toResponse(visit),
                booking,
                facilities.tableResponseOrNull(visit.getTableId()),
                customer(visit.getCustomerId()),
                orders.findByVisitId(visitId).stream().map(this::orderDetail).toList(),
                payments.findByVisitId(visitId).stream().map(orderMapper::toResponse).toList(),
                inspections.findByVisitOrNull(visitId)
        );
    }

    public BookingDetailResponse bookingDetail(Long bookingId) {
        var booking = bookings.required(bookingId);
        var visit = visits.findByBookingId(bookingId).map(visitMapper::toResponse).orElse(null);
        var combo = bookings.comboOrNull(booking.getComboId());
        List<BookingItemResponse> items = bookings.menuOf(bookingId).stream()
                .map(line -> new BookingItemResponse(
                        menu.findById(line.getMenuItemId()).map(MenuItem::getName).orElse("Món"),
                        line.getUnitPrice(),
                        line.isIncluded()
                ))
                .toList();
        return new BookingDetailResponse(
                bookingMapper.toResponse(booking),
                facilities.tableResponseOrNull(booking.getTableId()),
                customer(booking.getCustomerId()),
                visit,
                combo == null ? null : combo.getName(),
                items
        );
    }

    private UserResponse customer(Long customerId) {
        return users.findById(customerId)
                .map(userMapper::toResponse)
                .orElse(new UserResponse(customerId, "unknown", null, "UNKNOWN"));
    }

    private OrderTicketDetailResponse orderDetail(OrderTicket ticket) {
        List<OrderLineDetailResponse> lines = orderItems.findByOrderId(ticket.getId()).stream()
                .map(this::lineDetail)
                .toList();
        return new OrderTicketDetailResponse(orderMapper.toResponse(ticket), lines);
    }

    private OrderLineDetailResponse lineDetail(OrderItem item) {
        String name = menu.findById(item.getMenuItemId()).map(MenuItem::getName).orElse("#" + item.getMenuItemId());
        return new OrderLineDetailResponse(
                item.getId(),
                item.getMenuItemId(),
                name,
                item.getQuantity(),
                item.getUnitPrice(),
                item.lineTotal()
        );
    }
}
