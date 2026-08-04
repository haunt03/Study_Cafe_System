package com.studycafe.dto.ordering.request;

import jakarta.validation.constraints.NotBlank;

public record PayRequest(@NotBlank String method) {
}
