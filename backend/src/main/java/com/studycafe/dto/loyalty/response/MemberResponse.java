package com.studycafe.dto.loyalty.response;

public record MemberResponse(
        Long id,
        Long userId,
        String tier,
        int points
) {
}
