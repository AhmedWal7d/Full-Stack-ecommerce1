package com.ecommerce.ecommerce.web;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.ecommerce.catalog.CategoryRepository;
import com.ecommerce.ecommerce.catalog.Product;
import com.ecommerce.ecommerce.catalog.ProductNotFoundException;
import com.ecommerce.ecommerce.catalog.ProductRepository;
import com.ecommerce.ecommerce.home.HomeMapper;
import com.ecommerce.ecommerce.home.dto.ChosenForYouProductDto;
import com.ecommerce.ecommerce.web.dto.WebProductDetailResponse;
import com.ecommerce.ecommerce.web.dto.WebStoreCategoryDto;

@Service
public class WebCatalogService {

	private final CategoryRepository categoryRepository;
	private final ProductRepository productRepository;

	public WebCatalogService(CategoryRepository categoryRepository, ProductRepository productRepository) {
		this.categoryRepository = categoryRepository;
		this.productRepository = productRepository;
	}

	@Transactional(readOnly = true)
	public List<WebStoreCategoryDto> listActiveCategories() {
		return categoryRepository.findByActiveTrueOrderBySortOrderAsc().stream()
				.map(c -> new WebStoreCategoryDto(c.getId(), c.getSlug(), c.getTitleAr(), c.getTitleEn()))
				.toList();
	}

	@Transactional(readOnly = true)
	public List<ChosenForYouProductDto> listActiveProducts(Long categoryId) {
		var list = categoryId != null && categoryId > 0
				? productRepository.findByCategoryIdActiveWithCategory(categoryId)
				: productRepository.findAllActiveWithCategory();
		return list.stream().map(HomeMapper::toChosenProduct).toList();
	}

	@Transactional(readOnly = true)
	public List<ChosenForYouProductDto> searchProducts(String query, int limit) {
		if (query == null) {
			return List.of();
		}
		String trimmed = query.trim();
		if (trimmed.isEmpty()) {
			return List.of();
		}
		String safe = trimmed.replace("%", "").replace("_", "");
		if (safe.isEmpty()) {
			return List.of();
		}
		if (safe.length() > 120) {
			safe = safe.substring(0, 120);
		}
		int cap = Math.max(1, Math.min(limit, 50));
		return productRepository.searchActiveWithCategory(safe, PageRequest.of(0, cap)).stream()
				.map(HomeMapper::toChosenProduct)
				.toList();
	}

	private static final int RELATED_PAGE = 12;

	@Transactional(readOnly = true)
	public WebProductDetailResponse getProductDetailBySlug(String slug) {
		if (slug == null || slug.isBlank()) {
			throw new ProductNotFoundException();
		}
		String s = slug.trim();
		if (s.contains("..") || s.contains("//")) {
			throw new ProductNotFoundException();
		}
		String href = s.startsWith("/") ? s : "/products/" + s;
		Product p = productRepository.findByActiveTrueAndProductHref(href).orElse(null);
		if (p == null && !href.startsWith("/")) {
			p = productRepository.findByActiveTrueAndProductHref("/" + href).orElse(null);
		}
		if (p == null && href.startsWith("/")) {
			p = productRepository.findByActiveTrueAndProductHref(href.substring(1)).orElse(null);
		}
		if (p == null) {
			throw new ProductNotFoundException();
		}
		var productDto = HomeMapper.toChosenProduct(p);
		String categorySlug = p.getCategory() != null ? p.getCategory().getSlug() : null;
		List<Product> related = buildRelatedProducts(p);
		var relatedDtos = related.stream().map(HomeMapper::toChosenProduct).toList();
		return new WebProductDetailResponse(productDto, p.getSku(), categorySlug, relatedDtos);
	}

	/** نفس التصنيف أولاً، ثم تعبئة من باقي المنتجات النشطة حتى يظهر شريط ذي صلة. */
	private List<Product> buildRelatedProducts(Product p) {
		List<Product> out = new ArrayList<>(RELATED_PAGE);
		Set<Long> seen = new HashSet<>();
		seen.add(p.getId());
		if (p.getCategory() != null) {
			for (Product x : productRepository.findRelatedInCategory(p.getCategory().getId(), p.getId(), PageRequest.of(0, RELATED_PAGE))) {
				if (seen.add(x.getId())) {
					out.add(x);
				}
			}
		}
		if (out.size() < RELATED_PAGE) {
			for (Product x : productRepository.findActiveExcluding(p.getId(), PageRequest.of(0, RELATED_PAGE * 3))) {
				if (out.size() >= RELATED_PAGE) {
					break;
				}
				if (seen.add(x.getId())) {
					out.add(x);
				}
			}
		}
		return out;
	}
}
