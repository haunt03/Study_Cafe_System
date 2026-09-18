package com.studycafe.dto.dashboard.response;

/** Top-selling menu item for dashboard. */
public record TopItemResponse(
        String name,
        Long quantitySold,
        Long revenue
) {
}
