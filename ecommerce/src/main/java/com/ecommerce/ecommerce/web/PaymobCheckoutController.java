package com.ecommerce.ecommerce.web;

import java.util.Map;

import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.ecommerce.ecommerce.checkout.PaymobPaymentService;
import com.ecommerce.ecommerce.web.dto.PaymobCheckoutResponse;
import com.ecommerce.ecommerce.web.dto.PaymobCheckoutStartRequest;
import com.ecommerce.ecommerce.web.dto.PaymobSandboxConfirmRequest;
import com.ecommerce.ecommerce.web.dto.PaymentOrderStatusResponse;

/**
 * Card checkout for the storefront: create the order and hand back the gateway URL,
 * then report the order's status on the page the customer returns to.
 */
@RestController
@RequestMapping(value = "/api/web/checkout/paymob", produces = MediaType.APPLICATION_JSON_VALUE)
public class PaymobCheckoutController {

	private final PaymobPaymentService paymobPaymentService;

	public PaymobCheckoutController(PaymobPaymentService paymobPaymentService) {
		this.paymobPaymentService = paymobPaymentService;
	}

	/** Creates the order server-side and returns where to send the browser. */
	@PostMapping("/session")
	public PaymobCheckoutResponse startCheckout(
			@AuthenticationPrincipal UserDetails principal,
			@RequestParam(value = "lang", required = false) String lang,
			@RequestBody(required = false) PaymobCheckoutStartRequest body) {
		String returnBaseUrl = body != null ? body.returnBaseUrl() : null;
		String notificationBase = ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString();
		return paymobPaymentService.createCheckout(principal.getUsername(), lang, returnBaseUrl, notificationBase);
	}

	/** Order status for the return page (and for the order page after a reload). */
	@GetMapping("/orders/{reference}")
	public PaymentOrderStatusResponse orderStatus(
			@AuthenticationPrincipal UserDetails principal,
			@PathVariable("reference") String reference) {
		return paymobPaymentService.getStatus(principal.getUsername(), reference);
	}

	/** Called by the return page: verifies Paymob's signature and settles the order. */
	@PostMapping("/return/{reference}")
	public PaymentOrderStatusResponse confirmReturn(
			@AuthenticationPrincipal UserDetails principal,
			@PathVariable("reference") String reference,
			@RequestBody(required = false) Map<String, String> params) {
		Map<String, String> safe = params != null ? params : Map.of();
		return paymobPaymentService.confirmReturn(principal.getUsername(), reference, safe);
	}

	/** Sandbox-only: completes an order when the gateway keys are not configured yet. */
	@PostMapping("/sandbox/{reference}/confirm")
	public PaymentOrderStatusResponse confirmSandbox(
			@AuthenticationPrincipal UserDetails principal,
			@PathVariable("reference") String reference,
			@RequestBody(required = false) PaymobSandboxConfirmRequest body) {
		String result = body != null ? body.simulatedResult() : "paid";
		return paymobPaymentService.confirmSandbox(principal.getUsername(), reference, result);
	}
}
