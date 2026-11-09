package com.studycafe.dto.facility.request;

import com.studycafe.domain.facility.AccessoryKind;

public record AccessoryRequest(String name, AccessoryKind kind) {
}
