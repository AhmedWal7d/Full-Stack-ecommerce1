package com.ecommerce.ecommerce.web.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * عدّادات الفلاتر الجانبية: كل رقم محسوب على مجموعة المنتجات المطابقة
 * بعد تطبيق بقية الفلاتر (ما عدا الفلتر الذي يخصّه)، حتى لا يختفي أي خيار بلا سبب.
 */
public record ProductFacetsResponse(
		long total,
		PriceFacet price,
		List<CategoryFacet> categories,
		List<RatingFacet> ratings,
		List<OfferFacet> offers) {

	/** أقل/أعلى سعر داخل النطاق الحالي + القيم المختارة (null = غير مفعّلة). */
	public record PriceFacet(
			BigDecimal min,
			BigDecimal max,
			BigDecimal selectedMin,
			BigDecimal selectedMax) {
	}

	public record CategoryFacet(
			long id,
			String slug,
			String titleAr,
			String titleEn,
			long count) {
	}

	/** عدد المنتجات التي تقييمها ≥ {@code minRating}. */
	public record RatingFacet(int minRating, long count) {
	}

	/** عدد المنتجات التي خصمها ≥ {@code minDiscountPercent} (1 = عليها خصم). */
	public record OfferFacet(int minDiscountPercent, long count) {
	}
}
