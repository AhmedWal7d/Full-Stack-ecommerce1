package com.ecommerce.ecommerce.catalog;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;

/**
 * تصفية وترتيب قائمة منتجات المتجر.
 * <p>
 * A single normalised value object so the listing endpoint and the facets endpoint
 * apply exactly the same rules. Empty/absent values become neutral sentinels instead
 * of {@code null} — that keeps the JPQL query free of untyped null parameters.
 */
public record ProductFilter(
		String q,
		List<Long> categoryIds,
		BigDecimal minPrice,
		BigDecimal maxPrice,
		double minRating,
		int minDiscountPercent,
		boolean onSaleOnly,
		Sort sort,
		int limit,
		int offset) {

	public enum Sort {
		/** الترتيب الافتراضي (الأحدث/الأقدم حسب المعرّف). */
		DEFAULT("default"),
		PRICE_ASC("price-asc"),
		PRICE_DESC("price-desc"),
		RATING_DESC("rating-desc"),
		DISCOUNT_DESC("discount-desc"),
		TITLE_ASC("title-asc");

		private final String key;

		Sort(String key) {
			this.key = key;
		}

		public String key() {
			return key;
		}

		public static Sort from(String raw) {
			if (raw == null || raw.isBlank()) {
				return DEFAULT;
			}
			String k = raw.trim().toLowerCase(Locale.ROOT);
			for (Sort s : values()) {
				if (s.key.equals(k)) {
					return s;
				}
			}
			return DEFAULT;
		}
	}

	/** لا حد أدنى للسعر. */
	public static final BigDecimal NO_MIN_PRICE = BigDecimal.ZERO;
	/** لا حد أقصى للسعر (قيمة كبيرة بدل null حتى يبقى نوع المعامل معروفًا للاستعلام). */
	public static final BigDecimal NO_MAX_PRICE = new BigDecimal("999999999");

	public ProductFilter {
		q = q == null ? "" : q.trim();
		if (q.length() > 120) {
			q = q.substring(0, 120);
		}
		categoryIds = categoryIds == null
				? List.of()
				: List.copyOf(new LinkedHashSet<>(categoryIds));
		minPrice = minPrice == null || minPrice.signum() < 0 ? NO_MIN_PRICE : minPrice;
		maxPrice = maxPrice == null || maxPrice.signum() <= 0 ? NO_MAX_PRICE : maxPrice;
		if (maxPrice.compareTo(minPrice) < 0) {
			BigDecimal swap = minPrice;
			minPrice = maxPrice;
			maxPrice = swap;
		}
		minRating = Math.max(0d, Math.min(5d, minRating));
		minDiscountPercent = Math.max(0, Math.min(100, minDiscountPercent));
		sort = sort == null ? Sort.DEFAULT : sort;
		limit = Math.max(0, limit);
		offset = Math.max(0, offset);
	}

	/** يبني مُرشِّحًا من معاملات الـ HTTP (الفردي {@code categoryId} مدعوم للتوافق). */
	public static ProductFilter of(
			String q,
			Long categoryId,
			List<Long> categoryIds,
			BigDecimal minPrice,
			BigDecimal maxPrice,
			Double minRating,
			Integer minDiscount,
			boolean onSaleOnly,
			String sort,
			int limit,
			int offset) {
		List<Long> ids = new ArrayList<>();
		if (categoryIds != null) {
			for (Long id : categoryIds) {
				if (id != null && id > 0) {
					ids.add(id);
				}
			}
		}
		if (ids.isEmpty() && categoryId != null && categoryId > 0) {
			ids.add(categoryId);
		}
		return new ProductFilter(
				q,
				ids,
				minPrice,
				maxPrice,
				minRating == null ? 0d : minRating,
				minDiscount == null ? 0 : minDiscount,
				onSaleOnly,
				Sort.from(sort),
				limit,
				offset);
	}

	public boolean hasCategoryFilter() {
		return !categoryIds.isEmpty();
	}

	/** قائمة غير فارغة دائمًا حتى يبقى {@code in (:ids)} صالحًا. */
	public List<Long> categoryIdsOrNone() {
		return categoryIds.isEmpty() ? List.of(-1L) : categoryIds;
	}

	public boolean hasMinPrice() {
		return minPrice.signum() > 0;
	}

	public boolean hasMaxPrice() {
		return maxPrice.compareTo(NO_MAX_PRICE) < 0;
	}

	/** مرشّح السعر مفعّل؟ */
	public boolean hasPriceFilter() {
		return hasMinPrice() || hasMaxPrice();
	}

	public boolean hasRatingFilter() {
		return minRating > 0;
	}

	/** خصم مفعّل (سواء بحد أدنى للخصم أو «عليها خصم فقط»)؟ */
	public boolean hasOfferFilter() {
		return onSaleOnly || minDiscountPercent > 0;
	}

	/** نفس المرشّح لكن بلا سعر ولا تقييم — تُستخدم لبناء الـ facets. */
	public ProductFilter withoutPriceAndRating() {
		return new ProductFilter(
				q, categoryIds, NO_MIN_PRICE, NO_MAX_PRICE, 0d, 0, false, sort, 0, 0);
	}
}
