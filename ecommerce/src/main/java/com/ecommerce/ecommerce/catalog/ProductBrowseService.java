package com.ecommerce.ecommerce.catalog;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.ecommerce.home.HomeMapper;
import com.ecommerce.ecommerce.home.dto.ChosenForYouProductDto;
import com.ecommerce.ecommerce.web.dto.ProductFacetsResponse;
import com.ecommerce.ecommerce.web.dto.ProductFacetsResponse.CategoryFacet;
import com.ecommerce.ecommerce.web.dto.ProductFacetsResponse.OfferFacet;
import com.ecommerce.ecommerce.web.dto.ProductFacetsResponse.PriceFacet;
import com.ecommerce.ecommerce.web.dto.ProductFacetsResponse.RatingFacet;

/**
 * تصفية وترتيب المنتجات للواجهة العامة + حساب عدّادات الفلاتر.
 * <p>
 * الفلاتر التي تُترجَم إلى SQL (تصنيف، سعر، تقييم، نص بحث) تُطبَّق في الاستعلام،
 * أما الخصم والترتيب فيُحسبان في الذاكرة لأن الخصم مشتق من السعرين
 * ({@code originalPrice} و {@code currentPrice}) وليس عمودًا في الجدول.
 */
@Service
public class ProductBrowseService {

	/** مستويات الخصم المعروضة في الشريط الجانبي. */
	private static final int[] DISCOUNT_TIERS = {1, 10, 25, 50};
	/** مستويات التقييم المعروضة في الشريط الجانبي. */
	private static final int[] RATING_TIERS = {4, 3, 2};

	private final ProductRepository productRepository;
	private final CategoryRepository categoryRepository;

	public ProductBrowseService(ProductRepository productRepository, CategoryRepository categoryRepository) {
		this.productRepository = productRepository;
		this.categoryRepository = categoryRepository;
	}

	@Transactional(readOnly = true)
	public List<ChosenForYouProductDto> browse(ProductFilter filter) {
		List<Product> kept = matching(filter);
		return page(kept, filter).stream().map(HomeMapper::toChosenProduct).toList();
	}

	@Transactional(readOnly = true)
	public ProductFacetsResponse facets(ProductFilter filter) {
		ProductFilter scope = filter.withoutPriceAndRating();
		List<Product> rows = productRepository.searchActiveFiltered(
				needleOrNull(scope.q()),
				!scope.hasCategoryFilter(),
				scope.categoryIdsOrNone(),
				ProductFilter.NO_MIN_PRICE,
				ProductFilter.NO_MAX_PRICE,
				0d);

		long total = rows.stream()
				.filter(p -> matchesPrice(p, filter) && matchesRating(p, filter) && matchesOffer(p, filter))
				.count();

		// التصنيفات: نفس بقية الفلاتر (سعر/تقييم/خصم) بلا فلتر التصنيف نفسه،
		// حتى تظل بقية الأقسام ظاهرة بعدّادها بدل ما تختفي أعدادها.
		List<Product> categoryScope = productRepository.searchActiveFiltered(
				scope.q(),
				true,
				List.of(-1L),
				ProductFilter.NO_MIN_PRICE,
				ProductFilter.NO_MAX_PRICE,
				0d);

		List<CategoryFacet> categories = categoryRepository.findByActiveTrueOrderBySortOrderAsc().stream()
				.map(c -> new CategoryFacet(
						c.getId(),
						c.getSlug(),
						c.getTitleAr(),
						c.getTitleEn(),
						categoryScope.stream()
								.filter(p -> p.getCategory() != null && Objects.equals(p.getCategory().getId(), c.getId()))
								.filter(p -> matchesPrice(p, filter) && matchesRating(p, filter) && matchesOffer(p, filter))
								.count()))
				.toList();

		// نطاق السعر: بعد التصنيف والتقييم والخصم، بلا فلتر السعر نفسه.
		List<Product> priceScope = rows.stream()
				.filter(p -> matchesRating(p, filter) && matchesOffer(p, filter))
				.toList();
		BigDecimal min = priceScope.stream()
				.map(Product::getCurrentPrice)
				.filter(Objects::nonNull)
				.min(Comparator.naturalOrder())
				.orElse(BigDecimal.ZERO);
		BigDecimal max = priceScope.stream()
				.map(Product::getCurrentPrice)
				.filter(Objects::nonNull)
				.max(Comparator.naturalOrder())
				.orElse(BigDecimal.ZERO);

		List<RatingFacet> ratings = java.util.Arrays.stream(RATING_TIERS)
				.mapToObj(tier -> new RatingFacet(
						tier,
						rows.stream()
								.filter(p -> matchesPrice(p, filter) && matchesOffer(p, filter))
								.filter(p -> p.getRating() >= tier)
								.count()))
				.toList();

		List<OfferFacet> offers = java.util.Arrays.stream(DISCOUNT_TIERS)
				.mapToObj(tier -> new OfferFacet(
						tier,
						rows.stream()
								.filter(p -> matchesPrice(p, filter) && matchesRating(p, filter))
								.filter(p -> discountPercent(p) >= tier)
								.count()))
				.toList();

		return new ProductFacetsResponse(
				total,
				new PriceFacet(
						min,
						max,
						filter.hasMinPrice() ? filter.minPrice() : null,
						filter.hasMaxPrice() ? filter.maxPrice() : null),
				categories,
				ratings,
				offers);
	}

	/** نص البحث بعد التنظيف، أو null حين لا يوجد بحث. */
	private static String needleOrNull(String q) {
		if (q == null || q.isBlank()) {
			return null;
		}
		String safe = q.trim();
		return safe.isEmpty() ? null : safe;
	}

	/** المنتجات المطابقة (بعد الفلاتر كلها) بترتيبها المطلوب، بلا ترقيم صفحات. */
	private List<Product> matching(ProductFilter filter) {
		return productRepository.searchActiveFiltered(
						needleOrNull(filter.q()),
						!filter.hasCategoryFilter(),
						filter.categoryIdsOrNone(),
						filter.minPrice(),
						filter.maxPrice(),
						filter.minRating())
				.stream()
				.filter(p -> matchesOffer(p, filter))
				.sorted(comparator(filter.sort()))
				.toList();
	}

	private static List<Product> page(List<Product> rows, ProductFilter filter) {
		if (filter.limit() <= 0) {
			return filter.offset() <= 0
					? rows
					: rows.subList(Math.min(filter.offset(), rows.size()), rows.size());
		}
		int from = Math.min(filter.offset(), rows.size());
		int to = Math.min(from + filter.limit(), rows.size());
		return rows.subList(from, to);
	}

	private static boolean matchesPrice(Product p, ProductFilter f) {
		BigDecimal price = p.getCurrentPrice();
		if (price == null) {
			return false;
		}
		return price.compareTo(f.minPrice()) >= 0 && price.compareTo(f.maxPrice()) <= 0;
	}

	private static boolean matchesRating(Product p, ProductFilter f) {
		return p.getRating() >= f.minRating();
	}

	private static boolean matchesOffer(Product p, ProductFilter f) {
		if (f.onSaleOnly() && discountPercent(p) <= 0) {
			return false;
		}
		return f.minDiscountPercent() <= 0 || discountPercent(p) >= f.minDiscountPercent();
	}

	/** نسبة الخصم المحسوبة من السعرين (0 إن لم يكن هناك خصم). */
	public static int discountPercent(Product p) {
		BigDecimal current = p.getCurrentPrice();
		BigDecimal original = p.getOriginalPrice();
		if (current == null || original == null || original.signum() <= 0) {
			return 0;
		}
		if (original.compareTo(current) <= 0) {
			return 0;
		}
		BigDecimal ratio = BigDecimal.ONE.subtract(current.divide(original, 6, java.math.RoundingMode.HALF_UP));
		return ratio.multiply(BigDecimal.valueOf(100))
				.setScale(0, java.math.RoundingMode.HALF_UP)
				.intValue();
	}

	private static Comparator<Product> comparator(ProductFilter.Sort sort) {
		Comparator<Product> byPrice = Comparator.comparing(
				Product::getCurrentPrice, Comparator.nullsLast(Comparator.naturalOrder()));
		Comparator<Product> byId = Comparator.comparing(Product::getId);
		return switch (sort) {
			case PRICE_ASC -> byPrice.thenComparing(byId);
			case PRICE_DESC -> byPrice.reversed().thenComparing(byId);
			case RATING_DESC -> Comparator.comparingDouble(Product::getRating).reversed().thenComparing(byId);
			case DISCOUNT_DESC -> Comparator.comparingInt(ProductBrowseService::discountPercent)
					.reversed()
					.thenComparing(byId);
			case TITLE_ASC -> Comparator.<Product, String>comparing(
					p -> p.getTitleEn() == null ? "" : p.getTitleEn().toLowerCase(java.util.Locale.ROOT))
					.thenComparing(byId);
			case DEFAULT -> byId;
		};
	}
}
