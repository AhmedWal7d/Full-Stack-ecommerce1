package com.ecommerce.ecommerce.auth;

import java.util.Locale;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.ecommerce.auth.dto.AuthResponse;
import com.ecommerce.ecommerce.security.JwtService;
import com.ecommerce.ecommerce.user.AppUser;
import com.ecommerce.ecommerce.user.AppUserRepository;
import com.ecommerce.ecommerce.web.Messages;

/**
 * "Sign in with Google": verifies the ID token Google hands to the browser, then signs the
 * person in with the same JWT the email/password login issues. An existing account with the
 * same verified email is linked (and its Google subject stored); otherwise a new
 * {@code ROLE_USER} account is created with no usable password.
 */
@Service
public class GoogleAuthService {

	private static final Logger log = LoggerFactory.getLogger(GoogleAuthService.class);

	private static final int NAME_MAX = 100;

	private final AppUserRepository appUserRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtService jwtService;
	private final GoogleTokenVerifier tokenVerifier;
	private final String clientId;

	public GoogleAuthService(
			AppUserRepository appUserRepository,
			PasswordEncoder passwordEncoder,
			JwtService jwtService,
			GoogleTokenVerifier tokenVerifier,
			@Value("${app.google.client-id:}") String clientId) {
		this.appUserRepository = appUserRepository;
		this.passwordEncoder = passwordEncoder;
		this.jwtService = jwtService;
		this.tokenVerifier = tokenVerifier;
		this.clientId = clientId == null ? "" : clientId.trim();
	}

	public String clientId() {
		return clientId;
	}

	public boolean configured() {
		return !clientId.isEmpty();
	}

	@Transactional
	public AuthResponse signIn(String credential) {
		if (!configured()) {
			throw new GoogleNotConfiguredException();
		}
		GoogleTokenVerifier.GoogleIdentity identity = tokenVerifier.verify(credential, clientId);
		if (!identity.emailVerified()) {
			throw new InvalidGoogleTokenException("email not verified by Google");
		}
		String email = identity.email().trim().toLowerCase(Locale.ROOT);
		AppUser user = appUserRepository.findByEmail(email).orElse(null);
		boolean created = false;
		if (user == null) {
			user = new AppUser();
			user.setEmail(email);
			user.setFirstName(firstName(identity));
			user.setLastName(lastName(identity));
			// A Google account has no password of its own: store an unusable random hash so the
			// email/password login still refuses it, and a later password reset can set a real one.
			user.setPasswordHash(passwordEncoder.encode(UUID.randomUUID().toString()));
			user.setAuthority("ROLE_USER");
			user.setGoogleSub(identity.subject());
			try {
				appUserRepository.saveAndFlush(user);
				created = true;
			}
			catch (DataIntegrityViolationException ex) {
				user = appUserRepository.findByEmail(email)
						.orElseThrow(() -> new InvalidGoogleTokenException("account could not be created"));
			}
		}
		if (user.getGoogleSub() == null || user.getGoogleSub().isBlank()) {
			user.setGoogleSub(identity.subject());
			appUserRepository.save(user);
		}
		String token = jwtService.generateToken(user.getEmail());
		String fullName = (nullToEmpty(user.getFirstName()) + " " + nullToEmpty(user.getLastName())).trim();
		log.info("Google sign-in for {} ({})", email, created ? "new account" : "existing account");
		return AuthResponse.of(
				created ? 201 : 200,
				created ? Messages.REGISTER_OK : Messages.LOGIN_OK,
				fullName,
				token,
				user.getEmail(),
				user.getAuthority());
	}

	private static String firstName(GoogleTokenVerifier.GoogleIdentity identity) {
		String given = trimToNull(identity.givenName());
		if (given != null) {
			return clamp(given);
		}
		String[] parts = splitName(identity.name());
		return clamp(parts[0]);
	}

	private static String lastName(GoogleTokenVerifier.GoogleIdentity identity) {
		String family = trimToNull(identity.familyName());
		if (family != null) {
			return clamp(family);
		}
		String[] parts = splitName(identity.name());
		return clamp(parts[1]);
	}

	private static String[] splitName(String name) {
		String trimmed = trimToNull(name);
		if (trimmed == null) {
			return new String[] { "Google", "User" };
		}
		int space = trimmed.indexOf(' ');
		if (space < 0) {
			return new String[] { trimmed, "User" };
		}
		return new String[] { trimmed.substring(0, space).trim(), trimmed.substring(space + 1).trim() };
	}

	private static String clamp(String value) {
		String v = value == null || value.isBlank() ? "Google" : value.trim();
		return v.length() > NAME_MAX ? v.substring(0, NAME_MAX) : v;
	}

	private static String trimToNull(String value) {
		if (value == null) {
			return null;
		}
		String trimmed = value.trim();
		return trimmed.isEmpty() ? null : trimmed;
	}

	private static String nullToEmpty(String value) {
		return value == null ? "" : value;
	}
}
