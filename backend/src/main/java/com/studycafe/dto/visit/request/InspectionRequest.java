package com.studycafe.dto.visit.request;

import com.studycafe.domain.facility.AccessoryCheckResult;

import java.util.List;

public record InspectionRequest(
        Long inspectorId,
        List<Item> items
) {
    public record Item(Long accessoryId, AccessoryCheckResult result, String note) {
    }
}
