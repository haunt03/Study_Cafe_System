package com.studycafe.dto.facility.response;

import java.util.List;

public record CafeTableResponse(
        Long id,
        Long branchId,
        Long areaId,
        String areaName,
        Long floorId,
        String floorName,
        String code,
        int capacity,
        String status,
        List<AccessoryResponse> accessories
) {
}
