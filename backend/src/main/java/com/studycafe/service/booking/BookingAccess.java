package com.studycafe.service.booking;

import com.studycafe.exception.BusinessRuleViolationException;

/** Khách chỉ thấy và tạo đặt chỗ của chính mình. Nhân viên được xem toàn quầy. */
public final class BookingAccess {

    private BookingAccess() {
    }

    /** null nghĩa là nhân viên xem mọi booking. */
    public static Long scopeCustomer(Long requested, Long callerId, boolean staff) {
        if (!staff) {
            return callerId;
        }
        return requested;
    }

    public static Long customerOnCreate(Long requested, Long callerId, boolean staff) {
        if (!staff) {
            return callerId;
        }
        return requested;
    }

    public static void ensureOwnOrStaff(Long bookingCustomerId, Long callerId, boolean staff) {
        if (!staff && !bookingCustomerId.equals(callerId)) {
            throw new BusinessRuleViolationException("Booking does not belong to this customer");
        }
    }
}
