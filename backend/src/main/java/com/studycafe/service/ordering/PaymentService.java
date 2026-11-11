package com.studycafe.service.ordering;

import com.studycafe.domain.booking.Booking;
import com.studycafe.domain.booking.BookingStatus;
import com.studycafe.domain.facility.Area;
import com.studycafe.domain.facility.CafeTable;
import com.studycafe.domain.ordering.Invoice;
import com.studycafe.domain.ordering.OrderItem;
import com.studycafe.domain.ordering.OrderStatus;
import com.studycafe.domain.ordering.OrderTicket;
import com.studycafe.domain.ordering.Payment;
import com.studycafe.domain.visit.Visit;
import com.studycafe.dto.ordering.response.VisitBillResponse;
import com.studycafe.exception.BusinessRuleViolationException;
import com.studycafe.repository.facility.AreaRepository;
import com.studycafe.repository.facility.CafeTableRepository;
import com.studycafe.repository.ordering.InvoiceRepository;
import com.studycafe.repository.ordering.OrderItemRepository;
import com.studycafe.repository.ordering.OrderRepository;
import com.studycafe.repository.ordering.PaymentRepository;
import com.studycafe.service.audit.AuditService;
import com.studycafe.service.booking.BookingService;
import com.studycafe.service.loyalty.MemberService;
import com.studycafe.service.visit.VisitService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Thanh toán visit và trả trước khi đặt chỗ. */
@Service
@Transactional
public class PaymentService {

    private final OrderRepository orders;
    private final OrderItemRepository items;
    private final PaymentRepository payments;
    private final InvoiceRepository invoices;
    private final VisitService visits;
    private final MemberService members;
    private final AuditService audit;
    private final CafeTableRepository tables;
    private final AreaRepository areas;
    private final BookingService bookings;

    public PaymentService(
            OrderRepository orders,
            OrderItemRepository items,
            PaymentRepository payments,
            InvoiceRepository invoices,
            VisitService visits,
            MemberService members,
            AuditService audit,
            CafeTableRepository tables,
            AreaRepository areas,
            BookingService bookings
    ) {
        this.orders = orders;
        this.items = items;
        this.payments = payments;
        this.invoices = invoices;
        this.visits = visits;
        this.members = members;
        this.audit = audit;
        this.tables = tables;
        this.areas = areas;
        this.bookings = bookings;
    }

    /**
     * Khách trả trước phí ngồi theo khung giờ booking, rồi xác nhận giữ bàn.
     * Chỉ áp dụng booking đang PENDING và chưa có khoản PREPAY.
     */
    public Payment prepayBooking(Long bookingId, String method) {
        Booking booking = bookings.required(bookingId);
        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new BusinessRuleViolationException("Only a pending booking can be prepaid");
        }
        boolean already = payments.findByBookingId(bookingId).stream()
                .anyMatch(p -> "PREPAY".equals(p.getKind()));
        if (already) {
            throw new BusinessRuleViolationException("Booking is already prepaid");
        }
        BigDecimal fee = bookings.seatCharge(bookingId, booking.getStartAt(), booking.getEndAt())
                .add(bookings.extraCharge(bookingId));
        if (fee.signum() <= 0) {
            throw new BusinessRuleViolationException("Nothing to pay");
        }
        Payment payment = payments.save(Payment.prepay(bookingId, fee, method));
        invoices.save(new Invoice(payment.getId(), fee));
        bookings.confirm(bookingId, true);
        members.awardForPayment(booking.getCustomerId(), fee.intValue());
        audit.record(booking.getCustomerId(), "PREPAY", "PAYMENT", payment.getId(),
                "Prepaid seat fee " + fee);
        return payment;
    }

    /** Xem phí ngồi, món, tiền đã trả trước và số còn phải thu. */
    @Transactional(readOnly = true)
    public VisitBillResponse preview(Long visitId) {
        Visit visit = visits.required(visitId);
        BigDecimal food = foodAmount(visitId).add(extrasOf(visit));
        LocalDateTime end = visit.getCheckedOutAt() == null ? LocalDateTime.now() : visit.getCheckedOutAt();
        BigDecimal seat = seatOf(visit, end);
        BigDecimal prepaid = prepaidOf(visit);
        BigDecimal due = seat.add(food).subtract(prepaid);
        if (due.signum() < 0) {
            due = BigDecimal.ZERO;
        }
        return new VisitBillResponse(visitId, seat, food, prepaid, due);
    }

    /**
     * Thanh toán phần còn lại của visit rồi checkout.
     * Tiền trả trước của booking được trừ vào phí ngồi. Số còn lại có thể bằng 0.
     */
    public Payment payVisit(Long visitId, String method) {
        if (!orders.findByVisitIdAndStatus(visitId, OrderStatus.DRAFT).isEmpty()) {
            throw new BusinessRuleViolationException("Cannot pay visit with draft orders");
        }
        Visit visit = visits.activeVisit(visitId);
        BigDecimal foodAmount = foodAmount(visitId).add(extrasOf(visit));
        BigDecimal seatFee = seatOf(visit, LocalDateTime.now());
        BigDecimal gross = foodAmount.add(seatFee);
        if (gross.signum() <= 0) {
            throw new BusinessRuleViolationException("Nothing to pay");
        }
        BigDecimal due = gross.subtract(prepaidOf(visit));
        if (due.signum() < 0) {
            due = BigDecimal.ZERO;
        }
        orders.findByVisitIdAndStatus(visitId, OrderStatus.CONFIRMED).forEach(OrderTicket::markPaid);
        Payment payment = payments.save(new Payment(visitId, due, method));
        invoices.save(new Invoice(payment.getId(), due));
        Visit completed = visits.complete(visitId);
        members.awardForPayment(completed.getCustomerId(), due.intValue());
        audit.record(completed.getCustomerId(), "PAY", "PAYMENT", payment.getId(),
                "Visit paid due=" + due + " seat=" + seatFee + " food=" + foodAmount);
        return payment;
    }

    private BigDecimal foodAmount(Long visitId) {
        return orders.findByVisitIdAndStatus(visitId, OrderStatus.CONFIRMED).stream()
                .flatMap(order -> items.findByOrderId(order.getId()).stream())
                .map(OrderItem::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal prepaidOf(Visit visit) {
        if (visit.getBookingId() == null) {
            return BigDecimal.ZERO;
        }
        return payments.findByBookingId(visit.getBookingId()).stream()
                .filter(p -> "PREPAY".equals(p.getKind()) && "SUCCESS".equals(p.getStatus()))
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal extrasOf(Visit visit) {
        if (visit.getBookingId() == null) {
            return BigDecimal.ZERO;
        }
        return bookings.extraCharge(visit.getBookingId());
    }

    private BigDecimal seatOf(Visit visit, LocalDateTime end) {
        if (visit.getBookingId() == null) {
            return seatFee(visit.getTableId(), visit.getCheckedInAt(), end);
        }
        return bookings.seatCharge(visit.getBookingId(), visit.getCheckedInAt(), end);
    }

    private BigDecimal seatFee(Long tableId, LocalDateTime start, LocalDateTime end) {
        CafeTable table = tables.findById(tableId)
                .orElseThrow(() -> new BusinessRuleViolationException("Table not found"));
        Area area = areas.findById(table.getAreaId())
                .orElseThrow(() -> new BusinessRuleViolationException("Area not found"));
        return area.calculateSeatFee(start, end);
    }
}
