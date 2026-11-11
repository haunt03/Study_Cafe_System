package com.studycafe.config;

import com.studycafe.exception.BusinessRuleViolationException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/** Người dùng đang đăng nhập, lấy từ JWT đã gắn vào SecurityContext. */
public final class CurrentUser {

    private CurrentUser() {
    }

    public static Long requireUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getDetails() instanceof Long userId)) {
            throw new BusinessRuleViolationException("Not authenticated");
        }
        return userId;
    }

    public static boolean hasAnyRole(String... roles) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) {
            return false;
        }
        for (String role : roles) {
            String expected = "ROLE_" + role;
            boolean match = auth.getAuthorities().stream().anyMatch(authority -> expected.equals(authority.getAuthority()));
            if (match) {
                return true;
            }
        }
        return false;
    }
}
