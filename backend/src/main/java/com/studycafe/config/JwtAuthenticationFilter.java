package com.studycafe.config;

import io.jsonwebtoken.Claims;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.*;

/** Filter đọc Bearer JWT và gắn Authentication vào SecurityContext. */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtService jwt;

    public JwtAuthenticationFilter(JwtService jwt) {
        this.jwt = jwt;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        String header = req.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            try {
                Claims c = jwt.parse(header.substring(7));
                List<?> roles = c.get("roles", List.class);
                // Spring Security yêu cầu prefix ROLE_ để khớp hasRole(...)
                var authorities = roles == null
                        ? List.<SimpleGrantedAuthority>of()
                        : roles.stream()
                                .map(Object::toString)
                                .map(r -> new SimpleGrantedAuthority("ROLE_" + r))
                                .toList();
                var authentication = new UsernamePasswordAuthenticationToken(c.getSubject(), null, authorities);
                Object uid = c.get("uid");
                if (uid instanceof Number number) {
                    authentication.setDetails(number.longValue());
                }
                SecurityContextHolder.getContext().setAuthentication(authentication);
            } catch (Exception ignored) {
                res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                return;
            }
        }
        chain.doFilter(req, res);
    }
}
