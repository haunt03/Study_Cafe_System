package com.studycafe;

import com.studycafe.domain.booking.*;
import com.studycafe.domain.facility.*;
import com.studycafe.domain.identity.User;
import com.studycafe.domain.inventory.Ingredient;
import com.studycafe.domain.ordering.OrderTicket;
import com.studycafe.exception.BusinessRuleViolationException;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.*;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class DomainRulesTest {
    @Test
    void unpaidHoldExpiresFifteenMinutesAfterPlacement() {
        LocalDateTime placed = LocalDateTime.now().minusMinutes(16);
        Booking b = new Booking(1L, 1L, 1L,
                LocalDateTime.now().plusHours(2), LocalDateTime.now().plusHours(4), placed);
        assertTrue(b.expireIfHoldElapsed(LocalDateTime.now()));
        assertEquals(BookingStatus.EXPIRED, b.getStatus());
    }

    @Test
    void unpaidHoldStaysOpenInsideFifteenMinutes() {
        Booking b = new Booking(1L, 1L, 1L,
                LocalDateTime.now().plusHours(2), LocalDateTime.now().plusHours(4),
                LocalDateTime.now().minusMinutes(10));
        assertFalse(b.expireIfHoldElapsed(LocalDateTime.now()));
        assertEquals(BookingStatus.PENDING, b.getStatus());
    }

    @Test
    void prepaidSeatExpiresFifteenMinutesAfterStartWithoutCheckIn() {
        LocalDateTime start = LocalDateTime.now().minusMinutes(16);
        Booking b = new Booking(1L, 1L, 1L, start, start.plusHours(2), start.minusHours(1));
        b.confirm(start.minusHours(1));
        b.markPrepaid();
        assertTrue(b.expireIfHoldElapsed(LocalDateTime.now()));
        assertEquals(BookingStatus.EXPIRED, b.getStatus());
    }

    @Test
    void prepaidSeatStaysUntilStartGrace() {
        LocalDateTime start = LocalDateTime.now().plusHours(2);
        Booking b = new Booking(1L, 1L, 1L, start, start.plusHours(5), LocalDateTime.now().minusHours(3));
        b.confirm(LocalDateTime.now().minusHours(3));
        b.markPrepaid();
        assertFalse(b.expireIfHoldElapsed(LocalDateTime.now()));
    }

    @Test
    void pendingBookingCanBeCheckedInDuringHold() {
        Booking b = new Booking(1L, 1L, 1L, LocalDateTime.now(), LocalDateTime.now().plusHours(1));
        b.ensureCanCheckIn(LocalDateTime.now());
        b.markCheckedIn();
        assertEquals(BookingStatus.CHECKED_IN, b.getStatus());
    }

    @Test
    void tableRejectsCheckInWhenNotEmpty() {
        CafeTable t = new CafeTable(1L, 1L, "A1", 1);
        t.book();
        assertThrows(BusinessRuleViolationException.class, t::checkIn);
    }

    @Test
    void tableCheckInFromBookingRequiresBooked() {
        CafeTable t = new CafeTable(1L, 1L, "A1", 1);
        assertThrows(BusinessRuleViolationException.class, t::checkInFromBooking);
        t.book();
        t.checkInFromBooking();
        assertEquals(TableStatus.CHECKIN, t.getStatus());
    }

    @Test
    void bookingMarkCheckedInFromConfirmed() {
        Booking b = new Booking(1L, 1L, 1L, LocalDateTime.now(), LocalDateTime.now().plusHours(1));
        b.confirm(LocalDateTime.now());
        b.markCheckedIn();
        assertEquals(BookingStatus.CHECKED_IN, b.getStatus());
    }

    @Test
    void lockedUserCannotAct() {
        User u = new User("a@b.com", "1", "hash");
        u.lock();
        assertThrows(BusinessRuleViolationException.class, u::ensureActive);
    }

    @Test
    void bookingsCannotOverlap() {
        Booking b = new Booking(1L, 1L, 1L, LocalDateTime.now(), LocalDateTime.now().plusHours(2));
        assertThrows(BusinessRuleViolationException.class, () -> OverbookChecker.ensureAvailable(List.of(b),
                LocalDateTime.now().plusHours(1), LocalDateTime.now().plusHours(3)));
    }

    @Test
    void draftOrderCannotBePaid() {
        OrderTicket order = new OrderTicket(1L, 1L, null);
        assertThrows(BusinessRuleViolationException.class, order::markPaid);
    }

    @Test
    void areaHourlyRoundsUpToNextHour() {
        Area area = new Area(1L, 1L, "Quiet", "silent");
        area.updatePricing(AreaPricingMode.HOURLY, new BigDecimal("25000"), null, null, false, null);
        LocalDateTime start = LocalDateTime.now();
        assertEquals(new BigDecimal("25000.00"), area.calculateSeatFee(start, start.plusMinutes(10)));
        assertEquals(new BigDecimal("50000.00"), area.calculateSeatFee(start, start.plusMinutes(61)));
    }

    @Test
    void comboChargesExtraHourAfterPackage() {
        Area area = new Area(1L, 1L, "Collab", "group");
        area.updatePricing(AreaPricingMode.COMBO, new BigDecimal("30000"), new BigDecimal("89000"), 180, true, "drink");
        LocalDateTime start = LocalDateTime.now();
        assertEquals(new BigDecimal("89000.00"), area.calculateSeatFee(start, start.plusMinutes(120)));
        assertEquals(new BigDecimal("119000.00"), area.calculateSeatFee(start, start.plusMinutes(181)));
    }
}
