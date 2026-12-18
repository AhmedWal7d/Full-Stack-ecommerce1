package com.ecommerce.ecommerce.auth.dto;

import com.ecommerce.ecommerce.web.Bilingual;

public record AuthResponse(int status, String message, String fullName, String token, String email, String authority) {

	public static AuthResponse of(int status, String bilingual, String fullName, String token, String email, String authority) {
		String auth = authority == null || authority.isBlank() ? "ROLE_USER" : authority.trim();
		return new AuthResponse(status, Bilingual.resolveForRequest(bilingual), fullName, token, email, auth);
	}
}
