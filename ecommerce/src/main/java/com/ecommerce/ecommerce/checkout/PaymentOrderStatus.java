package com.ecommerce.ecommerce.checkout;

/** Lifecycle of a storefront order paid through the card gateway. */
public enum PaymentOrderStatus {
	PENDING,
	PAID,
	FAILED
}
