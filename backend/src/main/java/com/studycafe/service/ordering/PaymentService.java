package com.studycafe.service.ordering;

import com.studycafe.domain.ordering.Invoice;
import com.studycafe.domain.ordering.OrderItem;
import com.studycafe.domain.ordering.OrderStatus;
import com.studycafe.domain.ordering.OrderTicket;
import com.studycafe.domain.ordering.Payment;
import com.studycafe.domain.visit.Visit;
import com.studycafe.exception.BusinessRuleViolationException;
import com.studycafe.repository.ordering.InvoiceRepository;
import com.studycafe.repository.ordering.OrderItemRepository;
import com.studycafe.repository.ordering.OrderRepository;
import com.studycafe.repository.ordering.PaymentRepository;
import com.studycafe.service.audit.AuditService;
import com.studycafe.service.loyalty.MemberService;
import com.studycafe.service.visit.VisitService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/** Thanh toán visit — gom order CONFIRMED, cấm DRAFT, cộng điểm thành viên. */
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

    public PaymentService(
            OrderRepository orders,
            OrderItemRepository items,
            PaymentRepository payments,
            InvoiceRepository invoices,
            VisitService visits,
            MemberService members,
            AuditService audit
    ) {
        this.orders = orders;
        this.items = items;
        this.payments = payments;
        this.invoices = invoices;
        this.visits = visits;
        this.members = members;
        this.audit = audit;
    }

    /**
     * Thanh toán toàn bộ visit.
     * BR: phải có ít nhất một order CONFIRMED; không được còn DRAFT.
     */
    public Payment payVisit(Long visitId, String method) {
        List<OrderTicket> confirmed = orders.findByVisitIdAndStatus(visitId, OrderStatus.CONFIRMED);
        if (confirmed.isEmpty()) {
            throw new BusinessRuleViolationException("Visit has no confirmed orders");
        }
        if (!orders.findByVisitIdAndStatus(visitId, OrderStatus.DRAFT).isEmpty()) {
            throw new BusinessRuleViolationException("Cannot pay visit with draft orders");
        }
        BigDecimal amount = confirmed.stream()
                .flatMap(order -> items.findByOrderId(order.getId()).stream())
                .map(OrderItem::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        confirmed.forEach(OrderTicket::markPaid);
        Payment payment = payments.save(new Payment(visitId, amount, method));
        invoices.save(new Invoice(payment.getId(), amount));
        Visit visit = visits.complete(visitId);
        members.awardForPayment(visit.getCustomerId(), amount.intValue());
        audit.record(visit.getCustomerId(), "PAY", "PAYMENT", payment.getId(), "Visit paid");
        return payment;
    }
}
