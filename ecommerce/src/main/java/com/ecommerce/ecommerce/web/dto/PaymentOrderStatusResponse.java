package com.ecommerce.ecommerce.web.dto;

import java.time.Instant;

public record PaymentOrderStatusResponse(
		String reference,
		String status,
		long amountCents,
		String currency,
		String itemsText,
		String mode,
		Instant createdAt,
		Instant paidAt) {
}
