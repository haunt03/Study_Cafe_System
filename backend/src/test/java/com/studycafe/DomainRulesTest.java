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
    void bookingExpiresFifteenMinutesAfterStart() {
        Booking b = new Booking(1L, 1L, 1L, LocalDateTime.now().minusMinutes(16), LocalDateTime.now().plusHours(1));
        assertTrue(b.expireAfter15Minutes(LocalDateTime.now()));
        assertEquals(BookingStatus.EXPIRED, b.getStatus());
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
    void insufficientInventoryBlocksDeduction() {
        Ingredient i = new Ingredient(1L, "Milk", "ml", BigDecimal.ONE, BigDecimal.ZERO);
        assertThrows(BusinessRuleViolationException.class, () -> i.deduct(BigDecimal.TEN));
    }
}
