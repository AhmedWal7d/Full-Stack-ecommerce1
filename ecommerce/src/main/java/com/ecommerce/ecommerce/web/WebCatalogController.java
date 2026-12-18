package com.ecommerce.ecommerce.web;

import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.ecommerce.home.dto.ChosenForYouProductDto;
import com.ecommerce.ecommerce.web.dto.WebProductDetailResponse;
import com.ecommerce.ecommerce.web.dto.WebStoreCategoryDto;

@RestController
@RequestMapping(value = "/api/web", produces = MediaType.APPLICATION_JSON_VALUE)
public class WebCatalogController {

	private final WebCatalogService webCatalogService;

	public WebCatalogController(WebCatalogService webCatalogService) {
		this.webCatalogService = webCatalogService;
	}

	/** التصنيفات النشطة للمتجر (تصفية المنتجات). {@code lang} للتوافق مع الواجهة فقط. */
	@GetMapping("/categories")
	public List<WebStoreCategoryDto> categories(@RequestParam(required = false) String lang) {
		return webCatalogService.listActiveCategories();
	}

	/**
	 * كل المنتجات النشطة، أو تصفية حسب التصنيف عند تمرير {@code categoryId}.
	 * {@code lang} للتوافق مع الواجهة فقط.
	 */
	@GetMapping("/products")
	public List<ChosenForYouProductDto> products(
			@RequestParam(required = false) Long categoryId,
			@RequestParam(required = false) String lang) {
		return webCatalogService.listActiveProducts(categoryId);
	}

	/**
	 * بحث منتجات النشطة بالاسم (عربي/إنجليزي) أو SKU.
	 * {@code q} فارغ أو مسافات فقط → قائمة فارغة. {@code limit} افتراضي 24، أقصى 50.
	 */
	@GetMapping("/search")
	public List<ChosenForYouProductDto> search(
			@RequestParam(name = "q", required = false) String q,
			@RequestParam(name = "limit", required = false, defaultValue = "24") int limit,
			@RequestParam(required = false) String lang) {
		return webCatalogService.searchProducts(q, limit);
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
