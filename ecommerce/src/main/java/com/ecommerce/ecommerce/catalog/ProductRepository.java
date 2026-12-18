package com.ecommerce.ecommerce.catalog;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, Long> {

	Optional<Product> findBySku(String sku);

	@Query("select p from Product p left join fetch p.category where p.featuredOnHome = true and p.active = true order by p.homeSortOrder asc")
	List<Product> findByFeaturedOnHomeTrueAndActiveTrueOrderByHomeSortOrderAsc();

	/** أقل سعر أولاً — مناسب لشريط «أفضل العروض». */
	@Query("select p from Product p left join fetch p.category where p.active = true order by p.currentPrice asc, p.id asc")
	List<Product> findActiveWithCategoryOrderByPriceAsc(Pageable pageable);

	/** أعلى تقييم — مناسب لشريط «الأكثر طلباً». */
	@Query("select p from Product p left join fetch p.category where p.active = true order by p.rating desc, p.id desc")
	List<Product> findActiveWithCategoryOrderByRatingDesc(Pageable pageable);

	@Query("select distinct p from Product p left join fetch p.category where p.active = true order by p.id asc")
	List<Product> findAllActiveWithCategory();

	@Query("select distinct p from Product p join fetch p.category where p.category.id = :categoryId and p.active = true order by p.id asc")
	List<Product> findByCategoryIdActiveWithCategory(@Param("categoryId") long categoryId);

	boolean existsBySku(String sku);

	boolean existsBySkuAndIdNot(String sku, long id);

	long countByCategoryId(long categoryId);

	/**
	 * بحث في أسماء المنتج (عربي/إنجليزي) أو SKU — منتجات نشطة فقط.
	 * لا تُستعمل {@code lower(titleAr)}: تُعطي نتائج خاطئة/فارغة لبعض نُسخ H2/Unicode مع العربية.
	 */
	@Query("""
			select distinct p from Product p left join fetch p.category
			where p.active = true
			and (
				p.titleAr like concat('%', :q, '%')
				or lower(p.titleEn) like lower(concat('%', :q, '%'))
				or (p.sku is not null and lower(p.sku) like lower(concat('%', :q, '%')))
			)
			order by p.id asc
			""")
	List<Product> searchActiveWithCategory(@Param("q") String q, Pageable pageable);

	/**
	 * قائمة المتجر مع تصفية اختيارية: نص بحث، تصنيفات، نطاق سعر، حد أدنى للتقييم.
	 * <p>
	 * {@code needle} يقبل null (يعني بلا بحث نصي) ويُمرَّر كنص البحث نفسه.
	 * نستخدم {@code locate} بدل {@code like} لأن Hibernate يولّد {@code like ? escape ''}
	 * وH2 في وضع Oracle لا يطابق أي صف مع {@code escape ''} — أي أن البحث بالاسم كان معطّلًا. بقية المعاملات غير قابلة لأن تكون null:
	 * {@code allCategories=true}، {@code NO_MIN_PRICE}/{@code NO_MAX_PRICE}، تقييم 0 تعني «بلا فلتر». التصنيف يُقارن
	 * عبر {@code p.category.id} (عمود المفتاح الأجنبي) حتى لا يتحول إلى join داخلي
	 * يستبعد المنتجات بلا تصنيف عند عدم التصفية.
	 */
	@Query("""
			select distinct p from Product p left join fetch p.category
			where p.active = true
			and (
				:needle is null
				or locate(:needle, p.titleAr) > 0
				or locate(lower(:needle), lower(p.titleEn)) > 0
				or (p.sku is not null and locate(lower(:needle), lower(p.sku)) > 0)
				or exists (
					select 1 from Category c
					where c = p.category
					and (
						locate(:needle, c.titleAr) > 0
						or locate(lower(:needle), lower(c.titleEn)) > 0
					)
				)
			)
			and (:allCategories = true or p.category.id in :categoryIds)
			and p.currentPrice >= :minPrice
			and p.currentPrice <= :maxPrice
			and p.rating >= :minRating
			order by p.id asc
			""")
	List<Product> searchActiveFiltered(
			@Param("needle") String needle,
			@Param("allCategories") boolean allCategories,
			@Param("categoryIds") List<Long> categoryIds,
			@Param("minPrice") java.math.BigDecimal minPrice,
			@Param("maxPrice") java.math.BigDecimal maxPrice,
			@Param("minRating") double minRating);

	Optional<Product> findByActiveTrueAndProductHref(String productHref);

	@Query("""
			select distinct p from Product p left join fetch p.category
			where p.active = true and p.category.id = :categoryId and p.id <> :excludeId
			order by p.id asc
			""")
	List<Product> findRelatedInCategory(
			@Param("categoryId") long categoryId,
			@Param("excludeId") long excludeId,
			Pageable pageable);

	@Query("""
			select distinct p from Product p left join fetch p.category
			where p.active = true and p.id <> :excludeId
			order by p.id asc
			""")
	List<Product> findActiveExcluding(@Param("excludeId") long excludeId, Pageable pageable);
}
