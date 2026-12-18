package com.ecommerce.ecommerce.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ContactSubmitRequest(
		@NotBlank @Size(max = 255) String name,
		@NotBlank @Email @Size(max = 255) String email,
		@Size(max = 64) String phone,
		@Size(max = 255) String subject,
		@NotBlank @Size(max = 8000) String message) {
}
