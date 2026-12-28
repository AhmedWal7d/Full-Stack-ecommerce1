package com.ecommerce.ecommerce.web.dto;

/** Answer to "start a card payment": where to send the browser, and which order it belongs to. */
public record PaymobCheckoutResponse(
		String reference,
		String checkoutUrl,
		long amountCents,
		String currency,
		String mode) {
}
