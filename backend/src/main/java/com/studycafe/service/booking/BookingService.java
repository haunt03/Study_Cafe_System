package com.studycafe.service.booking;

import com.studycafe.domain.booking.Booking;
import com.studycafe.domain.booking.BookingMenuLine;
import com.studycafe.domain.booking.BookingPrice;
import com.studycafe.domain.booking.BookingStatus;
import com.studycafe.domain.booking.OverbookChecker;
import com.studycafe.domain.booking.StudyCombo;
import com.studycafe.domain.catalog.MenuItem;
import com.studycafe.domain.facility.Area;
import com.studycafe.domain.facility.CafeTable;
import com.studycafe.domain.facility.TableStatus;
import com.studycafe.exception.BusinessRuleViolationException;
import com.studycafe.repository.booking.BookingMenuLineRepository;
import com.studycafe.repository.booking.BookingRepository;
import com.studycafe.repository.booking.StudyComboOptionRepository;
import com.studycafe.repository.booking.StudyComboRepository;
import com.studycafe.repository.catalog.MenuItemRepository;
import com.studycafe.repository.facility.AreaRepository;
import com.studycafe.repository.facility.CafeTableRepository;
import com.studycafe.service.audit.AuditService;
import com.studycafe.service.identity.UserAdminService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

/** Nghiệp vụ đặt bàn — tạo, xác nhận, hủy, hết hạn và đồng bộ trạng thái bàn. */
@Service
@Transactional
public class BookingService {

    private final BookingRepository bookings;
    private final CafeTableRepository tables;
    private final AreaRepository areas;
    private final UserAdminService users;
    private final AuditService audit;
    private final StudyComboRepository combos;
    private final StudyComboOptionRepository comboOptions;
    private final BookingMenuLineRepository menuLines;
    private final MenuItemRepository menuItems;

    public BookingService(
            BookingRepository bookings,
            CafeTableRepository tables,
            AreaRepository areas,
            UserAdminService users,
            AuditService audit,
            StudyComboRepository combos,
            StudyComboOptionRepository comboOptions,
            BookingMenuLineRepository menuLines,
            MenuItemRepository menuItems
    ) {
        this.bookings = bookings;
        this.tables = tables;
        this.areas = areas;
        this.users = users;
        this.audit = audit;
        this.combos = combos;
        this.comboOptions = comboOptions;
        this.menuLines = menuLines;
        this.menuItems = menuItems;
    }

    /**
     * Tạo booking. Combo cố định đổi thời lượng theo gói và bắt chọn một món trong gói.
     * menuItemIds là món khách tự ghép, tính thêm ngoài phí ngồi hoặc ngoài giá combo.
     */
    public Booking create(
            Long branchId,
            Long tableId,
            Long customerId,
            LocalDateTime start,
            LocalDateTime end,
            Long comboId,
            Long includedMenuItemId,
            List<Long> menuItemIds
    ) {
        users.required(customerId).ensureActive();
        StudyCombo combo = null;
        MenuItem included = null;
        if (comboId != null) {
            combo = combos.findById(comboId)
                    .orElseThrow(() -> new BusinessRuleViolationException("Combo not found"));
            if (!combo.isActive() || !combo.getBranchId().equals(branchId)) {
                throw new BusinessRuleViolationException("Combo is not available at this branch");
            }
            List<Long> allowed = comboOptions.findByComboId(comboId).stream()
                    .map(option -> option.getMenuItemId())
                    .toList();
            if (includedMenuItemId == null || !allowed.contains(includedMenuItemId)) {
                throw new BusinessRuleViolationException("Combo requires one menu item from its options");
            }
            included = availableItem(includedMenuItemId, branchId);
            end = start.plusMinutes(combo.getDurationMinutes());
        }
        OverbookChecker.ensureAvailable(bookings.findByTableId(tableId), start, end);
        Booking booking = bookings.save(new Booking(branchId, tableId, customerId, start, end));
        if (combo != null) {
            booking.attachCombo(combo.getId());
            menuLines.save(new BookingMenuLine(booking.getId(), included.getId(), BigDecimal.ZERO, true));
        }
        for (Long itemId : distinct(menuItemIds)) {
            if (included != null && itemId.equals(included.getId())) {
                continue;
            }
            MenuItem item = availableItem(itemId, branchId);
            menuLines.save(new BookingMenuLine(booking.getId(), item.getId(), item.getPrice(), false));
        }
        return booking;
    }

    /**
     * Xác nhận booking — chuyển bàn sang BOOKED nếu đang EMPTY.
     * prepaid=true chỉ khi khách đã trả trước, chỗ được giữ đến sau giờ bắt đầu.
     */
    public Booking confirm(Long id, boolean prepaid) {
        Booking booking = required(id);
        if (prepaid) {
            booking.markPrepaid();
        }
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

    /** Job hết hạn: chưa trả thì 15 phút sau lúc đặt; đã trả trước thì 15 phút sau startAt. */
    public int expireDue() {
        int expired = 0;
        LocalDateTime now = LocalDateTime.now();
        for (Booking booking : bookings.findByStatusIn(List.of(BookingStatus.PENDING, BookingStatus.CONFIRMED))) {
            BookingStatus before = booking.getStatus();
            if (booking.expireIfHoldElapsed(now)) {
                if (before == BookingStatus.CONFIRMED) {
                    releaseTableIfBooked(booking.getTableId());
                }
                expired++;
            }
        }
        return expired;
    }

    /** Phí ngồi theo khu, hoặc giá combo cộng quá giờ. */
    @Transactional(readOnly = true)
    public BigDecimal seatCharge(Long bookingId, LocalDateTime start, LocalDateTime end) {
        Booking booking = required(bookingId);
        return BookingPrice.seat(areaOf(booking.getTableId()), comboOf(booking), start, end);
    }

    /** Tổng giá các món khách tự chọn. Món nằm trong combo không tính thêm. */
    @Transactional(readOnly = true)
    public BigDecimal extraCharge(Long bookingId) {
        return menuLines.findByBookingId(bookingId).stream()
                .filter(line -> !line.isIncluded())
                .map(BookingMenuLine::getUnitPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public List<BookingMenuLine> menuOf(Long bookingId) {
        return menuLines.findByBookingId(bookingId);
    }

    public StudyCombo comboOrNull(Long comboId) {
        if (comboId == null) {
            return null;
        }
        return combos.findById(comboId).orElse(null);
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

    private StudyCombo comboOf(Booking booking) {
        if (booking.getComboId() == null) {
            return null;
        }
        return combos.findById(booking.getComboId())
                .orElseThrow(() -> new BusinessRuleViolationException("Combo not found"));
    }

    private Area areaOf(Long tableId) {
        CafeTable table = requiredTable(tableId);
        return areas.findById(table.getAreaId())
                .orElseThrow(() -> new BusinessRuleViolationException("Area not found"));
    }

    private MenuItem availableItem(Long itemId, Long branchId) {
        MenuItem item = menuItems.findById(itemId)
                .orElseThrow(() -> new BusinessRuleViolationException("Menu item not found"));
        if (!item.getBranchId().equals(branchId) || !item.isActive() || item.isSoldOut()) {
            throw new BusinessRuleViolationException("Menu item is not available");
        }
        return item;
    }

    private List<Long> distinct(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return new ArrayList<>(new LinkedHashSet<>(ids));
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
