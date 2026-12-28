package com.ecommerce.ecommerce.auth;

public class InvalidGoogleTokenException extends RuntimeException {

	public InvalidGoogleTokenException(String reason) {
		super("Invalid Google token: " + reason);
	}
}
