package com.ecommerce.ecommerce.web;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.ecommerce.catalog.ProductBrowseService;
import com.ecommerce.ecommerce.catalog.ProductFilter;
import com.ecommerce.ecommerce.home.dto.ChosenForYouProductDto;
import com.ecommerce.ecommerce.web.dto.ProductFacetsResponse;
import com.ecommerce.ecommerce.web.dto.WebProductDetailResponse;
import com.ecommerce.ecommerce.web.dto.WebStoreCategoryDto;

@RestController
@RequestMapping(value = "/api/web", produces = MediaType.APPLICATION_JSON_VALUE)
public class WebCatalogController {

	private final WebCatalogService webCatalogService;
	private final ProductBrowseService productBrowseService;

	public WebCatalogController(WebCatalogService webCatalogService, ProductBrowseService productBrowseService) {
		this.webCatalogService = webCatalogService;
		this.productBrowseService = productBrowseService;
	}

	/** التصنيفات النشطة للمتجر (تصفية المنتجات). {@code lang} للتوافق مع الواجهة فقط. */
	@GetMapping("/categories")
	public List<WebStoreCategoryDto> categories(@RequestParam(required = false) String lang) {
		return webCatalogService.listActiveCategories();
	}

	/**
	 * كل المنتجات النشطة، أو قائمة مصفّاة ومرتّبة.
	 * <p>
	 * كل الفلاتر اختيارية: {@code categoryId} (فردي، للتوافق) أو {@code categoryIds}
	 * (متعدد)، {@code minPrice}/{@code maxPrice}، {@code minRating}،
	 * {@code onSale} (عليها خصم فقط)، {@code minDiscount} (أدنى نسبة خصم)،
	 * {@code sort} = {@code default|price-asc|price-desc|rating-desc|discount-desc|title-asc}،
	 * و{@code limit}/{@code offset} للترقيم (0 = بلا حد).
	 * {@code lang} للتوافق مع الواجهة فقط.
	 */
	@GetMapping("/products")
	public List<ChosenForYouProductDto> products(
			@RequestParam(required = false) Long categoryId,
			@RequestParam(required = false) List<Long> categoryIds,
			@RequestParam(required = false) BigDecimal minPrice,
			@RequestParam(required = false) BigDecimal maxPrice,
			@RequestParam(required = false) Double minRating,
			@RequestParam(required = false) Integer minDiscount,
			@RequestParam(required = false, defaultValue = "false") boolean onSale,
			@RequestParam(required = false) String sort,
			@RequestParam(required = false, defaultValue = "0") int limit,
			@RequestParam(required = false, defaultValue = "0") int offset,
			@RequestParam(required = false) String lang) {
		ProductFilter filter = ProductFilter.of(
				null, categoryId, categoryIds, minPrice, maxPrice, minRating, minDiscount, onSale, sort, limit, offset);
		return productBrowseService.browse(filter);
	}

	/**
	 * عدّادات الفلاتر الجانبية لنفس معاملات {@code /products} (بلا {@code limit}/{@code offset})،
	 * مع {@code q} اختياريًا حتى تُحسب العدّادات داخل نتائج البحث.
	 * كل عدّاد محسوب مع بقية الفلاتر ما عدا الفلتر الذي يخصّه.
	 */
	@GetMapping("/products/facets")
	public ProductFacetsResponse facets(
			@RequestParam(required = false) String q,
			@RequestParam(required = false) Long categoryId,
			@RequestParam(required = false) List<Long> categoryIds,
			@RequestParam(required = false) BigDecimal minPrice,
			@RequestParam(required = false) BigDecimal maxPrice,
			@RequestParam(required = false) Double minRating,
			@RequestParam(required = false) Integer minDiscount,
			@RequestParam(required = false, defaultValue = "false") boolean onSale,
			@RequestParam(required = false) String sort,
			@RequestParam(required = false) String lang) {
		ProductFilter filter = ProductFilter.of(
				q, categoryId, categoryIds, minPrice, maxPrice, minRating, minDiscount, onSale, sort, 0, 0);
		return productBrowseService.facets(filter);
	}

	/**
	 * بحث منتجات النشطة بالاسم (عربي/إنجليزي) أو SKU — مع نفس فلاتر قائمة المنتجات.
	 * {@code q} فارغ أو مسافات فقط → قائمة فارغة. {@code limit} افتراضي 24، أقصى 50.
	 */
	@GetMapping("/search")
	public List<ChosenForYouProductDto> search(
			@RequestParam(name = "q", required = false) String q,
			@RequestParam(name = "limit", required = false, defaultValue = "24") int limit,
			@RequestParam(required = false) Long categoryId,
			@RequestParam(required = false) List<Long> categoryIds,
			@RequestParam(required = false) BigDecimal minPrice,
			@RequestParam(required = false) BigDecimal maxPrice,
			@RequestParam(required = false) Double minRating,
			@RequestParam(required = false) Integer minDiscount,
			@RequestParam(required = false, defaultValue = "false") boolean onSale,
			@RequestParam(required = false) String sort,
			@RequestParam(required = false) String lang) {
		if (q == null || q.isBlank()) {
			return List.of();
		}
		int cap = Math.max(1, Math.min(limit, 50));
		ProductFilter filter = ProductFilter.of(
				q, categoryId, categoryIds, minPrice, maxPrice, minRating, minDiscount, onSale, sort, cap, 0);
		return productBrowseService.browse(filter);
	}

	/**
	 * تفاصيل منتج نشط + منتجات ذات صلة (نفس التصنيف إن وُجد).
	 * {@code slug} آخر جزء من {@code productHref} مثل {@code torq-vacuum-2000w} أو المسار الكامل {@code /products/...}.
	 */
	@GetMapping("/products/slug/{slug}")
	public WebProductDetailResponse productDetail(
			@PathVariable("slug") String slug,
			@RequestParam(required = false) String lang) {
		return webCatalogService.getProductDetailBySlug(slug);
	}
}
