package com.ecommerce.ecommerce.web.dto;

import java.util.List;

import com.ecommerce.ecommerce.home.dto.ChosenForYouProductDto;

/**
 * صفحة منتج: البطاقة الكاملة + SKU + تصنيف للمسار + منتجات من نفس التصنيف.
 */
public record WebProductDetailResponse(
		ChosenForYouProductDto product,
		String sku,
		String categorySlug,
		List<ChosenForYouProductDto> related) {
}
