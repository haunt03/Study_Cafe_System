package com.studycafe.dto.visit.response;

import java.time.LocalDateTime;
import java.util.List;

public record InspectionResponse(
        Long id,
        Long visitId,
        LocalDateTime inspectedAt,
        Long inspectorId,
        boolean allOk,
        List<Item> items
) {
    public record Item(Long accessoryId, String accessoryName, String result, String note) {
    }
}
