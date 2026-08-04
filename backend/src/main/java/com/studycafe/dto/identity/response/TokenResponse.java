package com.studycafe.dto.identity.response;

import java.util.List;

/** Phản hồi đăng nhập / refresh — kèm userId để UI đặt bàn / POS. */
public record TokenResponse(
        String accessToken,
        String refreshToken,
        Long userId,
        String email,
        List<String> roles
) {
}
