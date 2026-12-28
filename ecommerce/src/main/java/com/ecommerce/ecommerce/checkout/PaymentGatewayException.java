package com.ecommerce.ecommerce.checkout;

/** The payment gateway refused or failed a request we made on the customer's behalf. */
public class PaymentGatewayException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public PaymentGatewayException(String message) {
		super(message);
	}

	public PaymentGatewayException(String message, Throwable cause) {
		super(message, cause);
	}
}
