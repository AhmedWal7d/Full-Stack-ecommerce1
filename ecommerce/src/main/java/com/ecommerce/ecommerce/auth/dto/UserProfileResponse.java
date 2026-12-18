package com.ecommerce.ecommerce.auth.dto;

import com.ecommerce.ecommerce.web.Bilingual;

public record UserProfileResponse(int status, String message, String email, String fullName, String phone, String authority) {

	public static UserProfileResponse of(int status, String bilingual, String email, String fullName, String phone, String authority) {
		String auth = authority == null || authority.isBlank() ? "ROLE_USER" : authority.trim();
		return new UserProfileResponse(status, Bilingual.resolveForRequest(bilingual), email, fullName, phone, auth);
	}
}
