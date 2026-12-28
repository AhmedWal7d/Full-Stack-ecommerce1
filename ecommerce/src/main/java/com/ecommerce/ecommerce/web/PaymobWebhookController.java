package com.ecommerce.ecommerce.web;

import java.util.Map;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.ecommerce.checkout.PaymobPaymentService;

/**
 * Paymob transaction-processed callback. Public (no JWT): Paymob calls it, and the
 * HMAC recomputed from the body is what makes the callback trustworthy.
 */
@RestController
@RequestMapping(value = "/api/web/checkout/paymob", produces = MediaType.APPLICATION_JSON_VALUE)
public class PaymobWebhookController {

	private final PaymobPaymentService paymobPaymentService;

	public PaymobWebhookController(PaymobPaymentService paymobPaymentService) {
		this.paymobPaymentService = paymobPaymentService;
	}

	@PostMapping("/webhook")
	public ResponseEntity<Map<String, String>> transactionCallback(
			@RequestBody(required = false) String rawBody,
			@RequestParam(value = "hmac", required = false) String hmac) {
		paymobPaymentService.handleCallback(rawBody, hmac);
		return ResponseEntity.ok(Map.of("received", "true"));
	}
}
