package com.ecommerce.ecommerce.auth;

public class GoogleNotConfiguredException extends RuntimeException {

	public GoogleNotConfiguredException() {
		super("Google sign-in is not configured: set app.google.client-id / GOOGLE_CLIENT_ID");
	}
}
