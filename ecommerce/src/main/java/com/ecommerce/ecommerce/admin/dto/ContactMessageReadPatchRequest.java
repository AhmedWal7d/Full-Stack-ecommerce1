package com.ecommerce.ecommerce.admin.dto;

import jakarta.validation.constraints.NotNull;

public record ContactMessageReadPatchRequest(@NotNull Boolean read) {
}
