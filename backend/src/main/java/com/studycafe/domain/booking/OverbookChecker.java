package com.studycafe.domain.booking;

import com.studycafe.exception.BusinessRuleViolationException;

import java.time.LocalDateTime;
import java.util.Collection;

/** Kiểm tra overbook — không cho trùng khung giờ trên cùng bàn. */
public final class OverbookChecker {

    private OverbookChecker() {
    }

    /** BR: từ chối nếu bất kỳ booking hiện có nào overlap với [start, end]. */
    public static void ensureAvailable(Collection<Booking> existing, LocalDateTime start, LocalDateTime end) {
        if (existing.stream().anyMatch(b -> b.overlaps(start, end))) {
            throw new BusinessRuleViolationException("Booking would overbook the table");
        }
    }
}
