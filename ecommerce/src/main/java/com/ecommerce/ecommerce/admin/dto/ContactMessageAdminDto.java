package com.ecommerce.ecommerce.admin.dto;

import java.time.Instant;

public record ContactMessageAdminDto(
		long id,
		Instant createdAt,
		String name,
		String email,
		String phone,
		String subject,
		String message,
		boolean read) {
}
