package com.ecommerce.ecommerce.home;

import java.util.List;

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

	/* عناوين الأشرطة مكتوبة هنا بدل application.properties لأن ملف الخصائص يُقرأ
	 * بترميز ISO-8859-1 فتظهر العربية مشوّشة في الواجهة. */
	private static final String CHOSEN_TITLE_AR = "اخترنا لك";
	private static final String CHOSEN_TITLE_EN = "Chosen for you";
	private static final String CHOSEN_CTA_AR = "عرض الكل";
	private static final String CHOSEN_CTA_EN = "View all";
	private static final String CHOSEN_CTA_HREF = "/c/home-decor";

	private static final String BEST_TITLE_AR = "أفضل العروض";
	private static final String BEST_TITLE_EN = "Best offers";
	private static final String BEST_CTA_AR = "كل العروض";
	private static final String BEST_CTA_EN = "All deals";
	private static final String BEST_CTA_HREF = "/c/offers";

	private static final String MOST_TITLE_AR = "الأكثر طلباً";
	private static final String MOST_TITLE_EN = "Most wanted";
	private static final String MOST_CTA_AR = "عرض الكل";
	private static final String MOST_CTA_EN = "View all";
	private static final String MOST_CTA_HREF = "/c/electronics";

	public HomeReadService(
			HomeMainSlideRepository mainSlideRepository,
			HomeCategoryTileRepository categoryTileRepository,
			MidBannerRepository midBannerRepository,
			ProductRepository productRepository) {
		this.mainSlideRepository = mainSlideRepository;
		this.categoryTileRepository = categoryTileRepository;
		this.midBannerRepository = midBannerRepository;
		this.productRepository = productRepository;
	}

	@Transactional(readOnly = true)
	public WebHomeResponse loadWebHome() {
		var main = mainSlideRepository.findByActiveTrueOrderBySortOrderAsc().stream().map(HomeMapper::toWebMain).toList();
		var categories = categoryTileRepository.findByActiveTrueOrderBySortOrderAsc().stream().map(HomeMapper::toWebCategory).toList();
		var featured = productRepository.findByFeaturedOnHomeTrueAndActiveTrueOrderByHomeSortOrderAsc().stream()
				.map(HomeMapper::toChosenProduct)
				.toList();
		var chosen = new ChosenForYouResponse(CHOSEN_TITLE_AR, CHOSEN_TITLE_EN, CHOSEN_CTA_AR, CHOSEN_CTA_EN, CHOSEN_CTA_HREF, featured);

		var bestProducts = productRepository.findActiveWithCategoryOrderByPriceAsc(PageRequest.of(0, RAIL_PAGE_SIZE)).stream()
				.map(HomeMapper::toChosenProduct)
				.toList();
		var bestOffers = new ChosenForYouResponse(BEST_TITLE_AR, BEST_TITLE_EN, BEST_CTA_AR, BEST_CTA_EN, BEST_CTA_HREF, bestProducts);

		var mostProducts = productRepository.findActiveWithCategoryOrderByRatingDesc(PageRequest.of(0, RAIL_PAGE_SIZE)).stream()
				.map(HomeMapper::toChosenProduct)
				.toList();
		var mostWanted = new ChosenForYouResponse(MOST_TITLE_AR, MOST_TITLE_EN, MOST_CTA_AR, MOST_CTA_EN, MOST_CTA_HREF, mostProducts);

		List<WebMidBannerDto> mids = midBannerRepository.findByActiveTrueOrderBySortOrderAsc().stream()
				.map(HomeMapper::toWebMid)
				.limit(2)
				.toList();
		return new WebHomeResponse(main, categories, chosen, bestOffers, mostWanted, mids);
	}
}
