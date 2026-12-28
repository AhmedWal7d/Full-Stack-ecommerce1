package com.ecommerce.ecommerce.auth;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.ecommerce.auth.dto.AuthResponse;
import com.ecommerce.ecommerce.web.Bilingual;
import com.ecommerce.ecommerce.web.dto.ApiErrorResponse;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Google Sign-In endpoints used by the storefront login page.
 *
 * <ul>
 * <li>{@code GET /api/auth/google/config} — the public OAuth client id the page needs to
 * render Google's button, or 503 when the deployment has no client configured.</li>
 * <li>{@code POST /api/auth/google} — body {@code {"credential": "<Google ID token>", "lang": "ar"}};
 * verifies the token and returns the same {@link AuthResponse} as {@code /api/auth/login}.</li>
 * </ul>
 */
@RestController
@RequestMapping("/api/auth/google")
public class GoogleAuthController {

	private final GoogleAuthService googleAuthService;

	public GoogleAuthController(GoogleAuthService googleAuthService) {
		this.googleAuthService = googleAuthService;
	}

	@GetMapping("/config")
	public ResponseEntity<?> config() {
		if (!googleAuthService.configured()) {
			return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
					.body(Map.of("error", "google_not_configured"));
		}
		return ResponseEntity.ok(Map.of("clientId", googleAuthService.clientId()));
	}

	@PostMapping
	public ResponseEntity<?> signIn(@RequestBody(required = false) GoogleSignInRequest request, HttpServletRequest http) {
		if (request == null || request.credential() == null || request.credential().isBlank()) {
			return ResponseEntity.badRequest().body(ApiErrorResponse.of(
					HttpStatus.BAD_REQUEST.value(),
					"missing_credential",
					Bilingual.of("بيانات جوجل ناقصة", "Google credential is missing"),
					http,
					List.of("credential")));
		}
		if (request.lang() != null && !request.lang().isBlank()
				&& (http.getParameter("lang") == null || http.getParameter("lang").isBlank())) {
			http.setAttribute(Bilingual.REQUEST_LANG_ATTR, request.lang().trim());
		}
		try {
			AuthResponse response = googleAuthService.signIn(request.credential());
			return ResponseEntity.status(response.status()).body(response);
		}
		catch (GoogleNotConfiguredException ex) {
			return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(ApiErrorResponse.of(
					HttpStatus.SERVICE_UNAVAILABLE.value(),
					"google_not_configured",
					Bilingual.of("تسجيل الدخول بجوجل غير مهيأ على هذا الخادم", "Google sign-in is not configured on this server"),
					http,
					null));
		}
		catch (InvalidGoogleTokenException ex) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiErrorResponse.of(
					HttpStatus.UNAUTHORIZED.value(),
					"invalid_google_token",
					Bilingual.of("تعذر التحقق من حساب جوجل، جرّب تاني", "Could not verify the Google account, try again"),
					http,
					null));
		}
	}

	record GoogleSignInRequest(String credential, String lang) {
	}
}
