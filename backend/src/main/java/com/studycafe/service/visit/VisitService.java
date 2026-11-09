package com.studycafe.service.visit;

import com.studycafe.domain.booking.Booking;
import com.studycafe.domain.booking.BookingStatus;
import com.studycafe.domain.facility.CafeTable;
import com.studycafe.domain.facility.TableStatus;
import com.studycafe.domain.visit.Visit;
import com.studycafe.domain.visit.VisitStatus;
import com.studycafe.exception.BusinessRuleViolationException;
import com.studycafe.repository.booking.BookingRepository;
import com.studycafe.repository.facility.CafeTableRepository;
import com.studycafe.repository.visit.VisitRepository;
import com.studycafe.service.audit.AuditService;
import com.studycafe.service.identity.UserAdminService;
import com.studycafe.domain.visit.VisitInspection;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Nghiệp vụ visit — check-in/out.
 * Walk-in: bàn phải EMPTY. Đặt trước: bàn BOOKED + bookingId khớp → CHECKIN.
 */
@Service
@Transactional
public class VisitService {

    private final VisitRepository visits;
    private final CafeTableRepository tables;
    private final BookingRepository bookings;
    private final UserAdminService users;
    private final AuditService audit;
    private final InspectionService inspectionService;

    public VisitService(
            VisitRepository visits,
            CafeTableRepository tables,
            BookingRepository bookings,
            UserAdminService users,
            AuditService audit,
            InspectionService inspectionService
    ) {
        this.visits = visits;
        this.tables = tables;
        this.bookings = bookings;
        this.users = users;
        this.audit = audit;
        this.inspectionService = inspectionService;
    }

    /**
     * Check-in khách vào bàn.
     * Có bookingId: validate bàn/khách, cho phép BOOKED→CHECKIN.
     * Walk-in (không bookingId): bắt buộc bàn EMPTY.
     */
    public Visit checkIn(Long tableId, Long customerId, Long bookingId) {
        users.required(customerId).ensureActive();
        if (visits.existsByTableIdAndStatus(tableId, VisitStatus.ACTIVE)) {
            throw new BusinessRuleViolationException("Table already has an active visit");
        }
        CafeTable table = tables.findById(tableId)
                .orElseThrow(() -> new BusinessRuleViolationException("Table not found"));

        if (bookingId != null) {
            Booking booking = bookings.findById(bookingId)
                    .orElseThrow(() -> new BusinessRuleViolationException("Booking not found"));
            // BR: booking phải khớp bàn và khách
            if (!booking.getTableId().equals(tableId) || !booking.getCustomerId().equals(customerId)) {
                throw new BusinessRuleViolationException("Booking does not match table or customer");
            }
            if (booking.getStatus() != BookingStatus.CONFIRMED) {
                throw new BusinessRuleViolationException("Booking must be confirmed before check-in");
            }
            // Đặt trước: bàn đã BOOKED khi confirm — chuyển sang CHECKIN
            if (table.getStatus() == TableStatus.BOOKED) {
                table.checkInFromBooking();
            } else {
                throw new BusinessRuleViolationException("Reserved table must be BOOKED before check-in");
            }
            booking.markCheckedIn();
        } else {
            // Walk-in: chỉ check-in khi bàn trống
            table.checkIn();
        }

        Visit visit = visits.save(new Visit(
                table.getBranchId(),
                tableId,
                customerId,
                bookingId,
                LocalDateTime.now()
        ));
        audit.record(customerId, "CHECK_IN", "VISIT", visit.getId(), "Visit checked in");
        return visit;
    }

    /** Visit theo id, mọi trạng thái. */
    public Visit required(Long visitId) {
        return visits.findById(visitId)
                .orElseThrow(() -> new BusinessRuleViolationException("Visit not found"));
    }

    /** Visit ACTIVE theo id (dùng khi tính phí trước checkout). */
    public Visit activeVisit(Long visitId) {
        Visit visit = visits.findById(visitId)
                .orElseThrow(() -> new BusinessRuleViolationException("Visit not found"));
        if (visit.getStatus() != VisitStatus.ACTIVE) {
            throw new BusinessRuleViolationException("Visit is not active");
        }
        return visit;
    }

    /** Visit đang active trên bàn. */
    public Visit active(Long tableId) {
        return visits.findByTableIdAndStatus(tableId, VisitStatus.ACTIVE)
                .orElseThrow(() -> new BusinessRuleViolationException("No active visit"));
    }

    /** Hoàn tất visit sau thanh toán — cần phiếu kiểm tra; hỏng → MAINTENANCE. */
    public Visit complete(Long visitId) {
        Visit visit = visits.findById(visitId)
                .orElseThrow(() -> new BusinessRuleViolationException("Visit not found"));
        VisitInspection inspection = inspectionService.requiredForCheckout(visitId);
        visit.complete(LocalDateTime.now());
        CafeTable table = tables.findById(visit.getTableId()).orElseThrow();
        if (inspection.isAllOk()) {
            table.free();
        } else {
            table.changeStatus(TableStatus.MAINTENANCE);
        }
        return visit;
    }
}
