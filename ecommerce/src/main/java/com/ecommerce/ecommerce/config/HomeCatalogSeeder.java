package com.ecommerce.ecommerce.config;

import java.io.InputStream;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;

import com.ecommerce.ecommerce.catalog.Category;
import com.ecommerce.ecommerce.catalog.CategoryRepository;
import com.ecommerce.ecommerce.catalog.Product;
import com.ecommerce.ecommerce.catalog.ProductRepository;
import com.ecommerce.ecommerce.home.entity.HomeCategoryTile;
import com.ecommerce.ecommerce.home.entity.HomeMainSlide;
import com.ecommerce.ecommerce.home.entity.MidBanner;
import com.ecommerce.ecommerce.home.repository.HomeCategoryTileRepository;
import com.ecommerce.ecommerce.home.repository.HomeMainSlideRepository;
import com.ecommerce.ecommerce.home.repository.MidBannerRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Seeds the whole demo storefront (categories, products, slides, category tiles
 * and mid banners) from {@code classpath:seed/catalog.json}.
 *
 * <p>The H2 file database is recreated on every Railway redeploy, so the demo
 * data has to live in the repository rather than in manual admin edits.
 */
@Configuration
public class HomeCatalogSeeder {

	private static final Logger log = LoggerFactory.getLogger(HomeCatalogSeeder.class);
	private static final String SEED = "seed/catalog.json";

	/** Ensures the catalog categories exist even when products were seeded elsewhere. */
	@Bean
	@Order(19)
	ApplicationRunner ensureCatalogCategories(CategoryRepository categories, ObjectMapper mapper) {
		return args -> {
			JsonNode root = readSeed(mapper);
			if (root == null) {
				return;
			}
			for (JsonNode c : root.path("categories")) {
				ensureCategory(categories, c.path("slug").asText(), c.path("titleAr").asText(),
						c.path("titleEn").asText(), c.path("sortOrder").asInt(0));
			}
		};
	}

	@Bean
	@Order(20)
	ApplicationRunner seedDemoCatalogIfEmpty(
			HomeMainSlideRepository slides,
			HomeCategoryTileRepository tiles,
			MidBannerRepository mids,
			CategoryRepository categories,
			ProductRepository products,
			ObjectMapper mapper) {
		return args -> {
			if (products.count() > 0) {
				return;
			}
			JsonNode root = readSeed(mapper);
			if (root == null) {
				return;
			}
			log.info("Seeding demo catalog from {}", SEED);

			Map<String, Category> bySlug = new HashMap<>();
			for (JsonNode c : root.path("categories")) {
				Category cat = ensureCategory(categories, c.path("slug").asText(), c.path("titleAr").asText(),
						c.path("titleEn").asText(), c.path("sortOrder").asInt(0));
				bySlug.put(cat.getSlug(), cat);
			}

			int productCount = 0;
			for (JsonNode n : root.path("products")) {
				Category cat = bySlug.get(n.path("categorySlug").asText());
				if (cat == null) {
					continue;
				}
				Product p = new Product();
				p.setCategory(cat);
				p.setSku(n.path("sku").asText());
				p.setProductHref(n.path("productHref").asText());
				p.setImageUrl(n.path("imageUrl").asText());
				p.setRating(n.path("rating").asDouble(4.5));
				p.setTitleAr(n.path("titleAr").asText());
				p.setTitleEn(n.path("titleEn").asText());
				p.setCurrentPrice(new BigDecimal(n.path("currentPrice").asText("0")));
				p.setOriginalPrice(new BigDecimal(n.path("originalPrice").asText("0")));
				p.setDiscountPercentAr(text(n, "discountAr"));
				p.setDiscountPercentEn(text(n, "discountEn"));
				p.setInstallmentSummaryAr(text(n, "installmentSummaryAr"));
				p.setInstallmentSummaryEn(text(n, "installmentSummaryEn"));
				p.setPromoFooterAr(text(n, "promoFooterAr"));
				p.setPromoFooterEn(text(n, "promoFooterEn"));
				p.setCategoryBadgeAr(text(n, "categoryBadgeAr"));
				p.setCategoryBadgeEn(text(n, "categoryBadgeEn"));
				p.setSpecialBadgeAr(text(n, "specialBadgeAr"));
				p.setSpecialBadgeEn(text(n, "specialBadgeEn"));
				p.setFeaturedOnHome(n.path("featured").asInt(0) == 1);
				p.setHomeSortOrder(n.path("homeSortOrder").asInt(0));
				p.setActive(true);
				products.save(p);
				productCount++;
			}

			int slideCount = 0;
			for (JsonNode n : root.path("slides")) {
				HomeMainSlide s = new HomeMainSlide();
				s.setImageUrl(n.path("imageUrl").asText());
				s.setTitleAr(n.path("titleAr").asText());
				s.setTitleEn(n.path("titleEn").asText());
				s.setSubtitleAr(n.path("subtitleAr").asText());
				s.setSubtitleEn(n.path("subtitleEn").asText());
				s.setCtaLabelAr(n.path("ctaLabelAr").asText());
				s.setCtaLabelEn(n.path("ctaLabelEn").asText());
				s.setCtaHref(n.path("ctaHref").asText());
				s.setSortOrder(n.path("sortOrder").asInt(0));
				s.setActive(true);
				slides.save(s);
				slideCount++;
			}

			int tileCount = 0;
			for (JsonNode n : root.path("tiles")) {
				HomeCategoryTile t = new HomeCategoryTile();
				t.setSlug(n.path("slug").asText());
				t.setImageUrl(n.path("imageUrl").asText());
				t.setTitleAr(n.path("titleAr").asText());
				t.setTitleEn(n.path("titleEn").asText());
				t.setSortOrder(n.path("sortOrder").asInt(0));
				t.setActive(true);
				tiles.save(t);
				tileCount++;
			}

			int bannerCount = 0;
			for (JsonNode n : root.path("banners")) {
				MidBanner b = new MidBanner();
				b.setImageUrl(n.path("imageUrl").asText());
				b.setTitleAr(n.path("titleAr").asText());
				b.setTitleEn(n.path("titleEn").asText());
				b.setLinkHref(n.path("linkHref").asText());
				b.setSortOrder(n.path("sortOrder").asInt(0));
				b.setActive(true);
				mids.save(b);
				bannerCount++;
			}

			log.info("Demo catalog seeded: {} categories, {} products, {} slides, {} tiles, {} banners",
					bySlug.size(), productCount, slideCount, tileCount, bannerCount);
		};
	}

	private static String text(JsonNode n, String field) {
		JsonNode v = n.path(field);
		return v.isMissingNode() || v.isNull() ? "" : v.asText();
	}

	private static JsonNode readSeed(ObjectMapper mapper) {
		try (InputStream in = new ClassPathResource(SEED).getInputStream()) {
			return mapper.readTree(in);
		} catch (Exception e) {
			log.warn("Could not read {}: {}", SEED, e.getMessage());
			return null;
		}
	}

	private static Category ensureCategory(CategoryRepository categories, String slug, String titleAr, String titleEn,
			int sortOrder) {
		return categories.findBySlug(slug).map(existing -> {
			existing.setTitleAr(titleAr);
			existing.setTitleEn(titleEn);
			existing.setSortOrder(sortOrder);
			existing.setActive(true);
			return categories.save(existing);
		}).orElseGet(() -> {
			Category c = new Category();
			c.setSlug(slug);
			c.setTitleAr(titleAr);
			c.setTitleEn(titleEn);
			c.setSortOrder(sortOrder);
			c.setActive(true);
			return categories.save(c);
		});
	}
}
