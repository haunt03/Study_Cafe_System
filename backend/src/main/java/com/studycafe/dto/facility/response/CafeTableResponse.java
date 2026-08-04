package com.studycafe.dto.facility.response;

public record CafeTableResponse(
        Long id,
        Long branchId,
        Long areaId,
        String code,
        int capacity,
        String status
) {
}
