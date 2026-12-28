package com.ecommerce.ecommerce.web.dto;

/** Optional client hints for the checkout: where the storefront lives (for the return redirect). */
public record PaymobCheckoutStartRequest(String returnBaseUrl) {
}
