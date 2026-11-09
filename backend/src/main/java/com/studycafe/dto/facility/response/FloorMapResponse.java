package com.studycafe.dto.facility.response;

import java.util.List;

/** Sơ đồ một tầng: các khu và bàn bên trong. */
public record FloorMapResponse(
        Long id,
        Long branchId,
        String name,
        int sortOrder,
        List<AreaMapResponse> areas
) {
    public record AreaMapResponse(
            AreaResponse area,
            List<CafeTableResponse> tables
    ) {
    }
}
