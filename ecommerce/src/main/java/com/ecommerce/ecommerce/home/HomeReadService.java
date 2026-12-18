package com.ecommerce.ecommerce.home;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.ecommerce.catalog.ProductRepository;
import com.ecommerce.ecommerce.home.dto.ChosenForYouResponse;
import com.ecommerce.ecommerce.home.repository.HomeCategoryTileRepository;
import com.ecommerce.ecommerce.home.repository.HomeMainSlideRepository;
import com.ecommerce.ecommerce.home.repository.MidBannerRepository;
import com.ecommerce.ecommerce.web.dto.WebHomeResponse;
import com.ecommerce.ecommerce.web.dto.WebMidBannerDto;

@Service
public class HomeReadService {

	private static final int RAIL_PAGE_SIZE = 8;

	private final HomeMainSlideRepository mainSlideRepository;
	private final HomeCategoryTileRepository categoryTileRepository;
	private final MidBannerRepository midBannerRepository;
	private final ProductRepository productRepository;

	private final String chosenTitleAr;
	private final String chosenTitleEn;
	private final String chosenCtaAr;
	private final String chosenCtaEn;
	private final String chosenCtaHref;

	private final String bestTitleAr;
	private final String bestTitleEn;
	private final String bestCtaAr;
	private final String bestCtaEn;
	private final String bestCtaHref;

	private final String mostTitleAr;
	private final String mostTitleEn;
	private final String mostCtaAr;
	private final String mostCtaEn;
	private final String mostCtaHref;

	public HomeReadService(
			HomeMainSlideRepository mainSlideRepository,
			HomeCategoryTileRepository categoryTileRepository,
			MidBannerRepository midBannerRepository,
			ProductRepository productRepository,
			@Value("${app.home.chosen-title-ar}") String chosenTitleAr,
			@Value("${app.home.chosen-title-en}") String chosenTitleEn,
			@Value("${app.home.chosen-cta-ar}") String chosenCtaAr,
			@Value("${app.home.chosen-cta-en}") String chosenCtaEn,
			@Value("${app.home.chosen-cta-href}") String chosenCtaHref,
			@Value("${app.home.best-title-ar}") String bestTitleAr,
			@Value("${app.home.best-title-en}") String bestTitleEn,
			@Value("${app.home.best-cta-ar}") String bestCtaAr,
			@Value("${app.home.best-cta-en}") String bestCtaEn,
			@Value("${app.home.best-cta-href}") String bestCtaHref,
			@Value("${app.home.most-title-ar}") String mostTitleAr,
			@Value("${app.home.most-title-en}") String mostTitleEn,
			@Value("${app.home.most-cta-ar}") String mostCtaAr,
			@Value("${app.home.most-cta-en}") String mostCtaEn,
			@Value("${app.home.most-cta-href}") String mostCtaHref) {
		this.mainSlideRepository = mainSlideRepository;
		this.categoryTileRepository = categoryTileRepository;
		this.midBannerRepository = midBannerRepository;
		this.productRepository = productRepository;
		this.chosenTitleAr = chosenTitleAr;
		this.chosenTitleEn = chosenTitleEn;
		this.chosenCtaAr = chosenCtaAr;
		this.chosenCtaEn = chosenCtaEn;
		this.chosenCtaHref = chosenCtaHref;
		this.bestTitleAr = bestTitleAr;
		this.bestTitleEn = bestTitleEn;
		this.bestCtaAr = bestCtaAr;
		this.bestCtaEn = bestCtaEn;
		this.bestCtaHref = bestCtaHref;
		this.mostTitleAr = mostTitleAr;
		this.mostTitleEn = mostTitleEn;
		this.mostCtaAr = mostCtaAr;
		this.mostCtaEn = mostCtaEn;
		this.mostCtaHref = mostCtaHref;
	}

	@Transactional(readOnly = true)
	public WebHomeResponse loadWebHome() {
		var main = mainSlideRepository.findByActiveTrueOrderBySortOrderAsc().stream().map(HomeMapper::toWebMain).toList();
		var categories = categoryTileRepository.findByActiveTrueOrderBySortOrderAsc().stream().map(HomeMapper::toWebCategory).toList();
		var featured = productRepository.findByFeaturedOnHomeTrueAndActiveTrueOrderByHomeSortOrderAsc().stream()
				.map(HomeMapper::toChosenProduct)
				.toList();
		var chosen = new ChosenForYouResponse(chosenTitleAr, chosenTitleEn, chosenCtaAr, chosenCtaEn, chosenCtaHref, featured);

		var bestProducts = productRepository.findActiveWithCategoryOrderByPriceAsc(PageRequest.of(0, RAIL_PAGE_SIZE)).stream()
				.map(HomeMapper::toChosenProduct)
				.toList();
		var bestOffers = new ChosenForYouResponse(bestTitleAr, bestTitleEn, bestCtaAr, bestCtaEn, bestCtaHref, bestProducts);

		var mostProducts = productRepository.findActiveWithCategoryOrderByRatingDesc(PageRequest.of(0, RAIL_PAGE_SIZE)).stream()
				.map(HomeMapper::toChosenProduct)
				.toList();
		var mostWanted = new ChosenForYouResponse(mostTitleAr, mostTitleEn, mostCtaAr, mostCtaEn, mostCtaHref, mostProducts);

		List<WebMidBannerDto> mids = midBannerRepository.findByActiveTrueOrderBySortOrderAsc().stream()
				.map(HomeMapper::toWebMid)
				.limit(2)
				.toList();
		return new WebHomeResponse(main, categories, chosen, bestOffers, mostWanted, mids);
	}
}
