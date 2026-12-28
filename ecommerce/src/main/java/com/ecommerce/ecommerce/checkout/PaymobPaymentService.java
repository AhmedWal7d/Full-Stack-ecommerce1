package com.ecommerce.ecommerce.checkout;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.ecommerce.cart.Cart;
import com.ecommerce.ecommerce.cart.CartItem;
import com.ecommerce.ecommerce.cart.CartItemRepository;
import com.ecommerce.ecommerce.cart.CartRepository;
import com.ecommerce.ecommerce.cart.CartService;
import com.ecommerce.ecommerce.cart.EmptyCartCheckoutException;
import com.ecommerce.ecommerce.user.AppUser;
import com.ecommerce.ecommerce.user.AppUserRepository;
import com.ecommerce.ecommerce.web.dto.CartLineResponse;
import com.ecommerce.ecommerce.web.dto.CartResponse;
import com.ecommerce.ecommerce.web.dto.PaymobCheckoutResponse;
import com.ecommerce.ecommerce.web.dto.PaymentOrderStatusResponse;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/**
 * Card payments through Paymob (Egypt): Intention API from the server, then the
 * customer finishes on Paymob's hosted Unified Checkout. The order is marked paid
 * only by a transaction callback whose HMAC verifies against our HMAC secret.
 *
 * <p>When {@code PAYMOB_SECRET_KEY} / {@code PAYMOB_PUBLIC_KEY} /
 * {@code PAYMOB_INTEGRATION_ID} are not set the service runs in
 * {@code sandbox-simulation} mode: orders are still created server-side and the
 * browser is sent to a clearly labelled test page where the documented Paymob
 * test card completes the payment locally. Nothing is charged and no card data
 * ever leaves the page.</p>
 */
@Service
public class PaymobPaymentService {

	private static final Logger log = LoggerFactory.getLogger(PaymobPaymentService.class);

	public static final String MODE_PAYMOB = "paymob";
	public static final String MODE_SANDBOX = "sandbox-simulation";

	/** Field order Paymob documents for the transaction-callback HMAC. */
	private static final List<String> HMAC_FIELDS = List.of(
			"amount_cents", "created_at", "currency", "error_occured", "has_parent_transaction", "obj.id",
			"integration_id", "is_3d_secure", "is_auth", "is_capture", "is_refunded", "is_standalone_payment",
			"is_voided", "order.id", "owner", "pending", "source_data.pan", "source_data.sub_type",
			"source_data.type", "success");

	/** Field order Paymob documents for the redirect (response) callback HMAC. */
	private static final List<String> RESPONSE_HMAC_FIELDS = List.of(
			"amount_cents", "created_at", "currency", "error_occured", "has_parent_transaction", "id",
			"integration_id", "is_3d_secure", "is_auth", "is_capture", "is_refunded", "is_standalone_payment",
			"is_voided", "order_id", "owner", "pending", "source_data.pan", "source_data.sub_type",
			"source_data.type", "success");

	private final CartService cartService;
	private final CartRepository cartRepository;
	private final CartItemRepository cartItemRepository;
	private final AppUserRepository appUserRepository;
	private final PaymentOrderRepository orderRepository;
	private final ObjectMapper objectMapper = new ObjectMapper();
	private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(15)).build();

	private final String secretKey;
	private final String publicKey;
	private final String integrationId;
	private final String hmacSecret;
	private final String baseUrl;
	private final String checkoutUrl;
	private final String publicBaseUrl;

	public PaymobPaymentService(
			CartService cartService,
			CartRepository cartRepository,
			CartItemRepository cartItemRepository,
			AppUserRepository appUserRepository,
			PaymentOrderRepository orderRepository,
			@Value("${paymob.secret-key:}") String secretKey,
			@Value("${paymob.public-key:}") String publicKey,
			@Value("${paymob.integration-id:}") String integrationId,
			@Value("${paymob.hmac-secret:}") String hmacSecret,
			@Value("${paymob.base-url:https://accept.paymob.com}") String baseUrl,
			@Value("${paymob.checkout-url:https://eg.checkout.paymob.com/}") String checkoutUrl,
			@Value("${app.public-base-url:http://localhost:5173}") String publicBaseUrl) {
		this.cartService = cartService;
		this.cartRepository = cartRepository;
		this.cartItemRepository = cartItemRepository;
		this.appUserRepository = appUserRepository;
		this.orderRepository = orderRepository;
		this.secretKey = trim(secretKey);
		this.publicKey = trim(publicKey);
		this.integrationId = trim(integrationId);
		this.hmacSecret = trim(hmacSecret);
		this.baseUrl = stripTrailingSlash(trim(baseUrl));
		this.checkoutUrl = stripTrailingSlash(trim(checkoutUrl));
		this.publicBaseUrl = stripTrailingSlash(trim(publicBaseUrl));
	}

	/** True when real Paymob test/live credentials are present. */
	public boolean isConfigured() {
		return !secretKey.isEmpty() && !publicKey.isEmpty() && !integrationId.isEmpty();
	}

	/**
	 * Creates the order server-side and returns the URL the browser must open:
	 * Paymob's Unified Checkout when keys are configured, otherwise the labelled
	 * sandbox page.
	 */
	@Transactional
	public PaymobCheckoutResponse createCheckout(String userEmail, String lang, String returnBaseUrl, String notificationUrl) {
		CartResponse cart = cartService.getCart(userEmail);
		if (cart.lines().isEmpty() || cart.grandTotal() == null || cart.grandTotal().signum() <= 0) {
			throw new EmptyCartCheckoutException();
		}
		AppUser user = loadUser(userEmail);
		long amountCents = toCents(cart.grandTotal());

		PaymentOrder order = new PaymentOrder();
		order.setReference(newReference());
		order.setUserEmail(user.getEmail());
		order.setAmountCents(amountCents);
		order.setCurrency("EGP");
		order.setItemsText(summarize(cart));
		order.setStatus(PaymentOrderStatus.PENDING);
		order.setGateway("paymob");
		order.setMode(isConfigured() ? MODE_PAYMOB : MODE_SANDBOX);
		order.setCreatedAt(Instant.now());
		orderRepository.save(order);

		String language = safeLang(lang);
		if (!isConfigured()) {
			String url = publicBaseUrl + "/checkout/paymob-sandbox?ref=" + encode(order.getReference())
					+ "&lang=" + language;
			return new PaymobCheckoutResponse(order.getReference(), url, amountCents, order.getCurrency(), MODE_SANDBOX);
		}

		JsonNode intention = createIntention(order, user, language, returnBaseUrl, notificationUrl);
		String clientSecret = intention.path("client_secret").asText("");
		if (clientSecret.isEmpty()) {
			throw new PaymentGatewayException("Paymob did not return a client secret");
		}
		order.setPaymobIntentionId(intention.path("id").asText(null));
		long paymobOrderId = intention.path("intention_order_id").asLong(0L);
		if (paymobOrderId > 0) {
			order.setPaymobOrderId(paymobOrderId);
		}
		orderRepository.save(order);

		String url = checkoutUrl + "/?publicKey=" + encode(publicKey) + "&clientSecret=" + encode(clientSecret);
		return new PaymobCheckoutResponse(order.getReference(), url, amountCents, order.getCurrency(), MODE_PAYMOB);
	}

	/** Status of one order, for the page Paymob sends the customer back to. */
	@Transactional(readOnly = true)
	public PaymentOrderStatusResponse getStatus(String userEmail, String reference) {
		PaymentOrder order = loadOwnedOrder(userEmail, reference);
		return toStatus(order);
	}

	/**
	 * Sandbox-only completion: the labelled test page reports what the documented
	 * Paymob test card did. Refused for orders created against real gateway keys.
	 */
	@Transactional
	public PaymentOrderStatusResponse confirmSandbox(String userEmail, String reference, String simulatedResult) {
		PaymentOrder order = loadOwnedOrder(userEmail, reference);
		if (!MODE_SANDBOX.equals(order.getMode())) {
			throw new PaymentGatewayException("Sandbox confirmation is only available while the gateway keys are not configured");
		}
		boolean paid = "paid".equalsIgnoreCase(trim(simulatedResult));
		applyResult(order, paid, 0L, paid ? "sandbox-simulation" : "sandbox-declined");
		return toStatus(order);
	}

	/**
	 * Confirms the payment from the page Paymob redirects the customer to. The redirect
	 * itself is only a hint: nothing is marked paid unless the signature Paymob computed
	 * over the redirect parameters verifies, the Paymob order id matches ours and the
	 * amount matches the order. This covers a webhook that is delayed or lost.
	 */
	@Transactional
	public PaymentOrderStatusResponse confirmReturn(String userEmail, String reference, Map<String, String> params) {
		PaymentOrder order = loadOwnedOrder(userEmail, reference);
		if (order.getStatus() == PaymentOrderStatus.PAID) {
			return toStatus(order);
		}
		if (hmacSecret.isEmpty()) {
			throw new PaymentGatewayException("The gateway signature cannot be verified because PAYMOB_HMAC_SECRET is not configured");
		}
		String received = trim(params.get("hmac"));
		StringBuilder payload = new StringBuilder();
		for (String field : RESPONSE_HMAC_FIELDS) {
			payload.append("order_id".equals(field) ? firstNonEmpty(params.get("order_id"), params.get("order")) : trim(params.get(field)));
		}
		String expected;
		try {
			expected = hmacSha512(payload.toString());
		}
		catch (Exception ex) {
			throw new PaymentGatewayException("Could not verify the gateway signature", ex);
		}
		if (received.isEmpty() || !constantTimeEquals(expected, received)) {
			throw new PaymentGatewayException("The gateway signature did not verify");
		}
		long gatewayOrderId = parseLong(firstNonEmpty(params.get("order_id"), params.get("order")));
		if (order.getPaymobOrderId() != null && gatewayOrderId != order.getPaymobOrderId()) {
			throw new PaymentGatewayException("The gateway order does not match this order");
		}
		long amountCents = parseLong(trim(params.get("amount_cents")));
		if (amountCents > 0 && amountCents != order.getAmountCents()) {
			throw new PaymentGatewayException("The paid amount does not match this order");
		}
		boolean success = "true".equalsIgnoreCase(trim(params.get("success")));
		applyResult(order, success, parseLong(trim(params.get("id"))), "redirect-return");
		return toStatus(order);
	}

	/**
	 * Transaction processed callback. Marks the order paid (or failed) only after the
	 * HMAC recomputed from the callback body matches the one Paymob sent.
	 */
	@Transactional
	public void handleCallback(String rawBody, String hmacFromQuery) {
		if (rawBody == null || rawBody.isBlank()) {
			return;
		}
		JsonNode root;
		try {
			root = objectMapper.readTree(rawBody);
		}
		catch (Exception ex) {
			log.warn("Paymob callback ignored: unreadable body ({})", ex.getMessage());
			return;
		}
		JsonNode obj = root.path("obj").isMissingNode() ? root : root.path("obj");
		if (obj.isMissingNode() || !obj.isObject()) {
			log.warn("Paymob callback ignored: no transaction object");
			return;
		}
		if (hmacSecret.isEmpty()) {
			log.warn("Paymob callback ignored: PAYMOB_HMAC_SECRET is not configured, so the callback cannot be trusted");
			return;
		}
		String received = !trim(hmacFromQuery).isEmpty() ? trim(hmacFromQuery) : root.path("hmac").asText("");
		String expected;
		try {
			expected = computeHmac(obj);
		}
		catch (Exception ex) {
			log.warn("Paymob callback ignored: HMAC could not be computed ({})", ex.getMessage());
			return;
		}
		if (received.isEmpty() || !constantTimeEquals(expected, received)) {
			log.warn("Paymob callback rejected: HMAC mismatch");
			return;
		}

		String reference = obj.path("order").path("merchant_order_id").asText("");
		long paymobOrderId = obj.path("order").path("id").asLong(0L);
		Optional<PaymentOrder> found = orderRepository.findByReference(reference);
		if (found.isEmpty() && paymobOrderId > 0) {
			found = orderRepository.findByPaymobOrderId(paymobOrderId);
		}
		if (found.isEmpty()) {
			log.warn("Paymob callback: no order for reference '{}' / paymob order {}", reference, paymobOrderId);
			return;
		}
		PaymentOrder order = found.get();
		if (obj.path("pending").asBoolean(false)) {
			log.info("Paymob callback for {} is still pending; waiting for the final result", order.getReference());
			return;
		}
		boolean success = obj.path("success").asBoolean(false);
		long transactionId = obj.path("id").asLong(0L);
		applyResult(order, success, transactionId, obj.path("data").path("message").asText(""));
	}

	private JsonNode createIntention(PaymentOrder order, AppUser user, String lang, String returnBaseUrl, String notificationUrl) {
		Map<String, Object> billing = new LinkedHashMap<>();
		billing.put("first_name", firstName(user));
		billing.put("last_name", lastName(user));
		billing.put("email", user.getEmail());
		billing.put("phone_number", phone(user));
		billing.put("street", "NA");
		billing.put("building", "NA");
		billing.put("floor", "NA");
		billing.put("apartment", "NA");
		billing.put("city", "NA");
		billing.put("state", "NA");
		billing.put("country", "EG");
		billing.put("postal_code", "NA");
		billing.put("shipping_method", "NA");

		Map<String, Object> customer = new LinkedHashMap<>();
		customer.put("first_name", firstName(user));
		customer.put("last_name", lastName(user));
		customer.put("email", user.getEmail());

		List<Map<String, Object>> items = new ArrayList<>();
		Map<String, Object> single = new LinkedHashMap<>();
		single.put("name", "Dakkan order " + order.getReference());
		single.put("amount", order.getAmountCents());
		single.put("quantity", 1);
		items.add(single);

		Map<String, Object> body = new LinkedHashMap<>();
		body.put("amount", order.getAmountCents());
		body.put("currency", order.getCurrency());
		body.put("payment_methods", List.of(Long.parseLong(integrationId)));
		body.put("items", items);
		body.put("billing_data", billing);
		body.put("customer", customer);
		body.put("special_reference", order.getReference());
		body.put("notification_url", notificationBase(notificationUrl) + "/api/web/checkout/paymob/webhook");
		body.put("redirection_url", storefrontBase(returnBaseUrl) + "/checkout/result?ref="
				+ encode(order.getReference()) + "&lang=" + lang);

		String payload;
		try {
			payload = objectMapper.writeValueAsString(body);
		}
		catch (Exception ex) {
			throw new PaymentGatewayException("Could not build the Paymob request", ex);
		}
		HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + "/v1/intention/"))
				.timeout(Duration.ofSeconds(25))
				.header("Authorization", "Token " + secretKey)
				.header("Content-Type", "application/json")
				.header("Accept", "application/json")
				.POST(HttpRequest.BodyPublishers.ofString(payload, StandardCharsets.UTF_8))
				.build();
		try {
			HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
			if (response.statusCode() / 100 != 2) {
				log.warn("Paymob intention failed: HTTP {} {}", response.statusCode(), shorten(response.body()));
				throw new PaymentGatewayException("Paymob intention failed (HTTP " + response.statusCode() + ")");
			}
			return objectMapper.readTree(response.body());
		}
		catch (PaymentGatewayException ex) {
			throw ex;
		}
		catch (Exception ex) {
			log.warn("Paymob intention call failed: {}", ex.toString());
			throw new PaymentGatewayException("Could not reach Paymob", ex);
		}
	}

	/** Marks the order once, and empties the cart when it was actually paid. */
	private void applyResult(PaymentOrder order, boolean success, long transactionId, String gatewayMessage) {
		if (order.getStatus() == PaymentOrderStatus.PAID) {
			return;
		}
		if (transactionId > 0) {
			order.setPaymobTransactionId(transactionId);
		}
		if (success) {
			order.setStatus(PaymentOrderStatus.PAID);
			order.setPaidAt(Instant.now());
			orderRepository.save(order);
			clearCart(order.getUserEmail());
		}
		else {
			order.setStatus(PaymentOrderStatus.FAILED);
			orderRepository.save(order);
			if (!gatewayMessage.isEmpty()) {
				log.info("Paymob declined order {}: {}", order.getReference(), gatewayMessage);
			}
		}
	}

	private void clearCart(String userEmail) {
		AppUser user = appUserRepository.findByEmail(normalize(userEmail)).orElse(null);
		if (user == null) {
			return;
		}
		Cart cart = cartRepository.findByUser(user).orElse(null);
		if (cart == null) {
			return;
		}
		List<CartItem> lines = cartItemRepository.findByCartOrderByIdAsc(cart);
		if (!lines.isEmpty()) {
			cartItemRepository.deleteAll(lines);
		}
	}

	private String computeHmac(JsonNode obj) throws Exception {
		StringBuilder payload = new StringBuilder();
		for (String field : HMAC_FIELDS) {
			payload.append(hmacValue(obj, field));
		}
		return hmacSha512(payload.toString());
	}

	private String hmacSha512(String payload) throws Exception {
		Mac mac = Mac.getInstance("HmacSHA512");
		mac.init(new SecretKeySpec(hmacSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA512"));
		byte[] digest = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
		return HexFormat.of().formatHex(digest);
	}

	private static String firstNonEmpty(String a, String b) {
		String first = trim(a);
		return first.isEmpty() ? trim(b) : first;
	}

	private static long parseLong(String value) {
		try {
			return Long.parseLong(value);
		}
		catch (NumberFormatException ex) {
			return 0L;
		}
	}

	private static String hmacValue(JsonNode obj, String field) {
		JsonNode node;
		if ("obj.id".equals(field)) {
			node = obj.path("id");
		}
		else if ("order.id".equals(field)) {
			node = obj.path("order").path("id");
		}
		else if (field.startsWith("source_data.")) {
			node = obj.path("source_data").path(field.substring("source_data.".length()));
		}
		else {
			node = obj.path(field);
		}
		if (node.isMissingNode() || node.isNull()) {
			return "";
		}
		if (node.isBoolean()) {
			return node.asBoolean() ? "true" : "false";
		}
		return node.asText();
	}

	private static boolean constantTimeEquals(String expected, String received) {
		return MessageDigest.isEqual(
				expected.toLowerCase(Locale.ROOT).getBytes(StandardCharsets.UTF_8),
				received.trim().toLowerCase(Locale.ROOT).getBytes(StandardCharsets.UTF_8));
	}

	private PaymentOrder loadOwnedOrder(String userEmail, String reference) {
		PaymentOrder order = orderRepository.findByReference(trim(reference))
				.orElseThrow(() -> new PaymentGatewayException("Unknown order reference"));
		if (!order.getUserEmail().equalsIgnoreCase(normalize(userEmail))) {
			throw new PaymentGatewayException("This order belongs to another account");
		}
		return order;
	}

	private AppUser loadUser(String email) {
		return appUserRepository.findByEmail(normalize(email))
				.orElseThrow(() -> new IllegalStateException("User not found"));
	}

	private static PaymentOrderStatusResponse toStatus(PaymentOrder order) {
		return new PaymentOrderStatusResponse(
				order.getReference(),
				order.getStatus().name().toLowerCase(Locale.ROOT),
				order.getAmountCents(),
				order.getCurrency(),
				order.getItemsText(),
				order.getMode(),
				order.getCreatedAt(),
				order.getPaidAt());
	}

	private static String summarize(CartResponse cart) {
		StringBuilder sb = new StringBuilder();
		for (CartLineResponse line : cart.lines()) {
			String title = line.titleAr() != null && !line.titleAr().isBlank() ? line.titleAr() : line.titleEn();
			if (sb.length() > 0) {
				sb.append(" · ");
			}
			sb.append(title == null ? line.sku() : title).append(" × ").append(line.quantity());
			if (sb.length() > 1800) {
				break;
			}
		}
		return sb.toString();
	}

	private static long toCents(BigDecimal amount) {
		return amount.multiply(BigDecimal.valueOf(100)).setScale(0, RoundingMode.HALF_UP).longValueExact();
	}

	private static String newReference() {
		String random = UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase(Locale.ROOT);
		return "DK" + System.currentTimeMillis() / 1000 + random;
	}

	private static String firstName(AppUser user) {
		return blankTo(user.getFirstName(), "Customer");
	}

	private static String lastName(AppUser user) {
		return blankTo(user.getLastName(), "Customer");
	}

	private static String phone(AppUser user) {
		String phone = trim(user.getPhone());
		return phone.isEmpty() ? "+201000000000" : phone;
	}

	private static String blankTo(String value, String fallback) {
		String v = trim(value);
		return v.isEmpty() ? fallback : v;
	}

	/** Where the browser goes back to: the storefront origin the client reported, else the configured one. */
	private String storefrontBase(String returnBaseUrl) {
		String base = trim(returnBaseUrl);
		if (base.isEmpty() || !(base.startsWith("http://") || base.startsWith("https://"))) {
			return publicBaseUrl;
		}
		return stripTrailingSlash(base);
	}

	/** Where Paymob posts callbacks: the host this API answered on, else the configured one. */
	private String notificationBase(String notificationUrl) {
		String base = trim(notificationUrl);
		if (base.isEmpty() || !(base.startsWith("http://") || base.startsWith("https://"))) {
			return publicBaseUrl;
		}
		return stripTrailingSlash(base);
	}

	private static String encode(String value) {
		return URLEncoder.encode(value, StandardCharsets.UTF_8);
	}

	private static String safeLang(String lang) {
		return "en".equalsIgnoreCase(trim(lang)) ? "en" : "ar";
	}

	private static String normalize(String email) {
		return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
	}

	private static String trim(String value) {
		return value == null ? "" : value.trim();
	}

	private static String stripTrailingSlash(String value) {
		String v = value;
		while (v.endsWith("/")) {
			v = v.substring(0, v.length() - 1);
		}
		return v;
	}

	private static String shorten(String body) {
		if (body == null) {
			return "";
		}
		return body.length() > 400 ? body.substring(0, 400) + "…" : body;
	}
}
