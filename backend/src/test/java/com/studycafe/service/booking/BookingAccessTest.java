package com.studycafe.service.booking;

import com.studycafe.exception.BusinessRuleViolationException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BookingAccessTest {

    @Test
    void customerListIsForcedToTheCaller() {
        assertEquals(4L, BookingAccess.scopeCustomer(99L, 4L, false));
        assertEquals(4L, BookingAccess.scopeCustomer(null, 4L, false));
    }

    @Test
    void staffMayListOneCustomerOrEveryone() {
        assertEquals(99L, BookingAccess.scopeCustomer(99L, 4L, true));
        assertNull(BookingAccess.scopeCustomer(null, 4L, true));
    }

    @Test
    void customerCannotCreateOrOpenSomeoneElsesBooking() {
        assertEquals(4L, BookingAccess.customerOnCreate(99L, 4L, false));
        assertEquals(99L, BookingAccess.customerOnCreate(99L, 4L, true));
        assertThrows(
                BusinessRuleViolationException.class,
                () -> BookingAccess.ensureOwnOrStaff(99L, 4L, false)
        );
        BookingAccess.ensureOwnOrStaff(4L, 4L, false);
        BookingAccess.ensureOwnOrStaff(99L, 4L, true);
    }
}
