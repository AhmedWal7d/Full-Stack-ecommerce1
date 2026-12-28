package com.ecommerce.ecommerce.auth;

import java.math.BigInteger;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.RSAPublicKeySpec;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/**
 * Verifies a Google ID token (the {@code credential} string Google Identity Services
 * hands to the browser) with no Google SDK: it downloads Google's public signing keys,
 * checks the RS256 signature, then the issuer, the audience and the expiry.
 */
@Component
public class GoogleTokenVerifier {

	private static final Logger log = LoggerFactory.getLogger(GoogleTokenVerifier.class);

	private static final String CERTS_URL = "https://www.googleapis.com/oauth2/v3/certs";
	private static final List<String> ISSUERS = List.of("https://accounts.google.com", "accounts.google.com");
	private static final Duration KEY_TTL = Duration.ofHours(6);

	private final ObjectMapper objectMapper = new ObjectMapper();
	private final HttpClient http = HttpClient.newBuilder()
			.connectTimeout(Duration.ofSeconds(10))
			.build();

	private volatile Map<String, PublicKey> cachedKeys = Map.of();
	private volatile Instant cachedAt = Instant.EPOCH;

	/** The claims this application uses from a verified token. */
	public record GoogleIdentity(
			String subject,
			String email,
			boolean emailVerified,
			String givenName,
			String familyName,
			String name,
			String picture) {
	}

	public GoogleIdentity verify(String idToken, String expectedAudience) {
		if (idToken == null || idToken.isBlank()) {
			throw new InvalidGoogleTokenException("empty token");
		}
		if (expectedAudience == null || expectedAudience.isBlank()) {
			throw new GoogleNotConfiguredException();
		}
		String[] parts = idToken.split("\\.");
		if (parts.length != 3) {
			throw new InvalidGoogleTokenException("malformed token");
		}
		JsonNode header = readJson(parts[0]);
		JsonNode claims = readJson(parts[1]);

		String alg = text(header, "alg");
		if (!"RS256".equals(alg)) {
			throw new InvalidGoogleTokenException("unexpected alg " + alg);
		}
		PublicKey key = publicKey(text(header, "kid"));

		byte[] signed = (parts[0] + "." + parts[1]).getBytes(StandardCharsets.US_ASCII);
		byte[] signature = Base64.getUrlDecoder().decode(pad(parts[2]));
		if (!signatureMatches(key, signed, signature)) {
			throw new InvalidGoogleTokenException("bad signature");
		}

		String issuer = text(claims, "iss");
		if (issuer == null || !ISSUERS.contains(issuer)) {
			throw new InvalidGoogleTokenException("unexpected issuer " + issuer);
		}
		if (!audienceMatches(claims.get("aud"), expectedAudience)) {
			throw new InvalidGoogleTokenException("audience mismatch");
		}
		Instant now = Instant.now();
		JsonNode exp = claims.get("exp");
		if (exp == null || !exp.isNumber()
				|| Instant.ofEpochSecond(exp.asLong()).isBefore(now.minusSeconds(60))) {
			throw new InvalidGoogleTokenException("token expired");
		}
		JsonNode iat = claims.get("iat");
		if (iat != null && iat.isNumber()
				&& Instant.ofEpochSecond(iat.asLong()).isAfter(now.plusSeconds(300))) {
			throw new InvalidGoogleTokenException("token issued in the future");
		}

		String email = text(claims, "email");
		if (email == null || email.isBlank()) {
			throw new InvalidGoogleTokenException("no email claim");
		}
		JsonNode verifiedNode = claims.get("email_verified");
		boolean emailVerified = verifiedNode != null
				&& ("true".equalsIgnoreCase(verifiedNode.asText()) || verifiedNode.asBoolean(false));

		return new GoogleIdentity(
				text(claims, "sub"),
				email,
				emailVerified,
				text(claims, "given_name"),
				text(claims, "family_name"),
				text(claims, "name"),
				text(claims, "picture"));
	}

	private boolean signatureMatches(PublicKey key, byte[] signed, byte[] signature) {
		try {
			Signature verifier = Signature.getInstance("SHA256withRSA");
			verifier.initVerify(key);
			verifier.update(signed);
			return verifier.verify(signature);
		}
		catch (Exception ex) {
			log.warn("Google token signature check failed: {}", ex.getMessage());
			return false;
		}
	}

	private boolean audienceMatches(JsonNode aud, String expectedAudience) {
		if (aud == null) {
			return false;
		}
		if (aud.isArray()) {
			for (JsonNode node : aud) {
				if (expectedAudience.equals(node.asText())) {
					return true;
				}
			}
			return false;
		}
		return expectedAudience.equals(aud.asText());
	}

	private PublicKey publicKey(String kid) {
		if (kid == null) {
			throw new InvalidGoogleTokenException("token has no kid");
		}
		PublicKey key = cachedKeys.get(kid);
		if (key != null && Instant.now().isBefore(cachedAt.plus(KEY_TTL))) {
			return key;
		}
		refreshKeys();
		key = cachedKeys.get(kid);
		if (key == null) {
			throw new InvalidGoogleTokenException("unknown signing key");
		}
		return key;
	}

	private synchronized void refreshKeys() {
		if (Instant.now().isBefore(cachedAt.plus(Duration.ofMinutes(5)))) {
			return;
		}
		try {
			HttpRequest request = HttpRequest.newBuilder(URI.create(CERTS_URL))
					.timeout(Duration.ofSeconds(10))
					.header("Accept", "application/json")
					.GET()
					.build();
			HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
			if (response.statusCode() != 200) {
				throw new IllegalStateException("certificates endpoint returned " + response.statusCode());
			}
			JsonNode body = objectMapper.readTree(response.body());
			Map<String, PublicKey> keys = new HashMap<>();
			for (JsonNode jwk : body.path("keys")) {
				String kid = text(jwk, "kid");
				String kty = text(jwk, "kty");
				String use = text(jwk, "use");
				if (kid == null || !"RSA".equals(kty) || (use != null && !"sig".equals(use))) {
					continue;
				}
				BigInteger modulus = new BigInteger(1, Base64.getUrlDecoder().decode(pad(text(jwk, "n"))));
				BigInteger exponent = new BigInteger(1, Base64.getUrlDecoder().decode(pad(text(jwk, "e"))));
				keys.put(kid, KeyFactory.getInstance("RSA").generatePublic(new RSAPublicKeySpec(modulus, exponent)));
			}
			if (keys.isEmpty()) {
				throw new IllegalStateException("no usable keys in certificates response");
			}
			cachedKeys = Map.copyOf(keys);
			cachedAt = Instant.now();
		}
		catch (Exception ex) {
			log.warn("Could not refresh Google signing keys: {}", ex.getMessage());
			if (cachedKeys.isEmpty()) {
				throw new InvalidGoogleTokenException("signing keys unavailable");
			}
		}
	}

	private JsonNode readJson(String base64UrlSegment) {
		try {
			byte[] json = Base64.getUrlDecoder().decode(pad(base64UrlSegment));
			return objectMapper.readTree(json);
		}
		catch (Exception ex) {
			throw new InvalidGoogleTokenException("unreadable token segment");
		}
	}

	private static String pad(String base64Url) {
		if (base64Url == null) {
			return "";
		}
		int remainder = base64Url.length() % 4;
		if (remainder == 0) {
			return base64Url;
		}
		return base64Url + "=".repeat(4 - remainder);
	}

	private static String text(JsonNode node, String field) {
		if (node == null) {
			return null;
		}
		JsonNode value = node.get(field);
		return value == null || value.isNull() ? null : value.asText();
	}
}
