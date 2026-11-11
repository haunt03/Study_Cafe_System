package com.studycafe.config;

import com.studycafe.exception.BusinessRuleViolationException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CurrentUserTest {

    @AfterEach
    void clear() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void requireUserIdReadsJwtUidFromAuthenticationDetails() {
        var auth = new UsernamePasswordAuthenticationToken(
                "customer@studycafe.com",
                null,
                List.of(new SimpleGrantedAuthority("ROLE_CUSTOMER"))
        );
        auth.setDetails(7L);
        SecurityContextHolder.getContext().setAuthentication(auth);

        assertEquals(7L, CurrentUser.requireUserId());
    }

    @Test
    void requireUserIdRejectsMissingAuthentication() {
        assertThrows(BusinessRuleViolationException.class, CurrentUser::requireUserId);
    }

    @Test
    void hasAnyRoleMatchesSpringRolePrefix() {
        var auth = new UsernamePasswordAuthenticationToken(
                "staff@studycafe.com",
                null,
                List.of(new SimpleGrantedAuthority("ROLE_STAFF"))
        );
        SecurityContextHolder.getContext().setAuthentication(auth);

        assertTrue(CurrentUser.hasAnyRole("STAFF", "MANAGER", "ADMIN"));
        assertFalse(CurrentUser.hasAnyRole("ADMIN"));
    }
}
