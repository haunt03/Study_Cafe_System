package com.studycafe.service.booking;

import com.studycafe.domain.booking.Booking;
import com.studycafe.domain.booking.BookingStatus;
import com.studycafe.domain.booking.OverbookChecker;
import com.studycafe.domain.facility.CafeTable;
import com.studycafe.domain.facility.TableStatus;
import com.studycafe.exception.BusinessRuleViolationException;
import com.studycafe.repository.booking.BookingRepository;
import com.studycafe.repository.facility.CafeTableRepository;
import com.studycafe.service.audit.AuditService;
import com.studycafe.service.identity.UserAdminService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/** Nghiệp vụ đặt bàn — tạo, xác nhận, hủy, hết hạn và đồng bộ trạng thái bàn. */
@Service
@Transactional
public class BookingService {

    private final BookingRepository bookings;
    private final CafeTableRepository tables;
    private final UserAdminService users;
    private final AuditService audit;

    public BookingService(
            BookingRepository bookings,
            CafeTableRepository tables,
            UserAdminService users,
            AuditService audit
    ) {
        this.bookings = bookings;
        this.tables = tables;
        this.users = users;
        this.audit = audit;
    }

    /** Tạo booking mới sau khi kiểm tra overbook và khách hàng active. */
    public Booking create(Long branchId, Long tableId, Long customerId, LocalDateTime start, LocalDateTime end) {
        users.required(customerId).ensureActive();
        OverbookChecker.ensureAvailable(bookings.findByTableId(tableId), start, end);
        return bookings.save(new Booking(branchId, tableId, customerId, start, end));
    }

    /**
     * Xác nhận booking — chuyển bàn sang BOOKED nếu đang EMPTY.
     * BR: book() chỉ chấp nhận bàn EMPTY.
     */
    public Booking confirm(Long id) {
        Booking booking = required(id);
        booking.confirm(LocalDateTime.now());
        CafeTable table = requiredTable(booking.getTableId());
        table.book();
        audit.record(booking.getCustomerId(), "CONFIRM", "BOOKING", id, "Booking confirmed");
        return booking;
    }

    /** Hủy booking — nếu đã CONFIRMED thì giải phóng bàn còn BOOKED. */
    public Booking cancel(Long id) {
        Booking booking = required(id);
        BookingStatus before = booking.getStatus();
        booking.cancel(LocalDateTime.now());
        if (before == BookingStatus.CONFIRMED) {
            releaseTableIfBooked(booking.getTableId());
        }
        audit.record(booking.getCustomerId(), "CANCEL", "BOOKING", id, "Booking cancelled");
        return booking;
    }

    /** Job hết hạn: PENDING/CONFIRMED quá 15 phút sau startAt → EXPIRED; giải phóng bàn nếu cần. */
    public int expireDue() {
        int expired = 0;
        LocalDateTime now = LocalDateTime.now();
        for (Booking booking : bookings.findByStatusIn(List.of(BookingStatus.PENDING, BookingStatus.CONFIRMED))) {
            BookingStatus before = booking.getStatus();
            if (booking.expireAfter15Minutes(now)) {
                if (before == BookingStatus.CONFIRMED) {
                    releaseTableIfBooked(booking.getTableId());
                }
                expired++;
            }
        }
        return expired;
    }

    /** Danh sách toàn bộ booking (quản lý / quầy). */
    public List<Booking> list() {
        return bookings.findAll();
    }

    /** Booking của một khách hàng. */
    public List<Booking> listByCustomer(Long customerId) {
        return bookings.findByCustomerId(customerId);
    }

    /** Lấy booking theo id hoặc ném lỗi. */
    public Booking required(Long id) {
        return bookings.findById(id).orElseThrow(() -> new BusinessRuleViolationException("Booking not found"));
    }

    /** Trả bàn về EMPTY nếu vẫn đang BOOKED (sau hủy/hết hạn booking đã xác nhận). */
    private void releaseTableIfBooked(Long tableId) {
        CafeTable table = requiredTable(tableId);
        if (table.getStatus() == TableStatus.BOOKED) {
            table.free();
        }
    }

    private CafeTable requiredTable(Long tableId) {
        return tables.findById(tableId)
                .orElseThrow(() -> new BusinessRuleViolationException("Table not found"));
    }
}
