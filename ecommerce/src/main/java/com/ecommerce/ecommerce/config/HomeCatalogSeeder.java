package com.ecommerce.ecommerce.config;

import java.math.BigDecimal;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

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

/**
 * Seeds the demo storefront (دكان): categories, products, home slides, category tiles and
 * mid banners. The H2 file database is recreated on every redeploy, so the demo data lives
 * in this class instead of in manual admin edits.
 */
@Configuration
public class HomeCatalogSeeder {

	private static final Logger log = LoggerFactory.getLogger(HomeCatalogSeeder.class);

	record CatSeed(String slug, String ar, String en, int order) {
	}

	record ProdSeed(String cat, String sku, String href, String img, double rating, String ar, String en,
			String price, String orig, String discAr, String discEn, String instAr, String instEn, String promoAr,
			String promoEn, String badgeAr, String badgeEn, String specialAr, String specialEn, boolean featured,
			int order) {
	}

	record SlideSeed(String img, String ar, String en, String subAr, String subEn, String ctaAr, String ctaEn,
			String href, int order) {
	}

	record TileSeed(String slug, String img, String ar, String en, int order) {
	}

	record BannerSeed(String img, String ar, String en, String href, int order) {
	}

	static final List<CatSeed> CATEGORIES = List.of(
			new CatSeed("mobile-tablet", "موبايلات وتابلت", "Mobiles & tablets", 1),
			new CatSeed("computer", "كمبيوتر ولابتوب", "Computers & laptops", 2),
			new CatSeed("electronics", "إلكترونيات وصوتيات", "Electronics & audio", 3),
			new CatSeed("kitchen", "مطبخ وأدوات طعام", "Kitchen & dining", 4),
			new CatSeed("home-decor", "بيت وديكور", "Home & decor", 5),
			new CatSeed("health-beauty", "صحة وجمال", "Health & beauty", 6),
			new CatSeed("accessories", "ساعات وإكسسوارات", "Watches & accessories", 7),
			new CatSeed("sports", "رياضة وخارج البيت", "Sports & outdoors", 8),
			new CatSeed("offers", "عروض الأسبوع", "Weekly offers", 9));

	static final List<ProdSeed> PRODUCTS = List.of(
			new ProdSeed("mobile-tablet", "SKU-DK-001", "/products/iphone-13-pro", "https://cdn.dummyjson.com/product-images/smartphones/iphone-13-pro/1.webp", 4.1, "آيفون 13 برو — 256 جيجا، رمادي", "iPhone 13 Pro", "53349", "62769", "خصم 15٪", "-15%", "أو 8٬890 ج.م/شهر على 6 شهور بدون فوائد", "or 8890 EGP/month for 6 months, interest free", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", true, 1),
			new ProdSeed("mobile-tablet", "SKU-DK-002", "/products/samsung-galaxy-s10", "https://cdn.dummyjson.com/product-images/smartphones/samsung-galaxy-s10/1.webp", 3.1, "سامسونج جالاكسي S10 — 128 جيجا، أسود", "Samsung Galaxy S10", "33949", "37729", "خصم 10٪", "-10%", "أو 5٬660 ج.م/شهر على 6 شهور بدون فوائد", "or 5660 EGP/month for 6 months, interest free", "", "", "موبايلات وتابلت", "Mobiles & tablets", "", "", true, 2),
			new ProdSeed("mobile-tablet", "SKU-DK-003", "/products/oppo-f19-pro-plus", "https://cdn.dummyjson.com/product-images/smartphones/oppo-f19-pro-plus/1.webp", 3.5, "أوبو F19 برو بلس — 128 جيجا", "Oppo F19 Pro Plus", "19399", "19399", "", "", "أو 3٬235 ج.م/شهر على 6 شهور بدون فوائد", "or 3235 EGP/month for 6 months, interest free", "", "", "موبايلات وتابلت", "Mobiles & tablets", "", "", false, 3),
			new ProdSeed("mobile-tablet", "SKU-DK-004", "/products/realme-c35", "https://cdn.dummyjson.com/product-images/smartphones/realme-c35/1.webp", 4.2, "ريلمي C35 — 64 جيجا، أزرق", "Realme C35", "7249", "9679", "خصم 25٪", "-25%", "أو 1٬210 ج.م/شهر على 6 شهور بدون فوائد", "or 1210 EGP/month for 6 months, interest free", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "وصل حديثاً", "New arrival", "", "", false, 4),
			new ProdSeed("mobile-tablet", "SKU-DK-005", "/products/vivo-s1", "https://cdn.dummyjson.com/product-images/smartphones/vivo-s1/1.webp", 3.5, "فيفو S1 — 128 جيجا", "Vivo S1", "12099", "12099", "", "", "أو 2٬015 ج.م/شهر على 6 شهور بدون فوائد", "or 2015 EGP/month for 6 months, interest free", "", "", "موبايلات وتابلت", "Mobiles & tablets", "", "", false, 5),
			new ProdSeed("mobile-tablet", "SKU-DK-006", "/products/ipad-mini-2021", "https://cdn.dummyjson.com/product-images/tablets/ipad-mini-2021-starlight/1.webp", 3.2, "آيباد ميني 2021 — 64 جيجا، ستارلايت", "iPad Mini 2021 Starlight", "24249", "26949", "خصم 10٪", "-10%", "أو 4٬040 ج.م/شهر على 6 شهور بدون فوائد", "or 4040 EGP/month for 6 months, interest free", "", "", "موبايلات وتابلت", "Mobiles & tablets", "", "", false, 6),
			new ProdSeed("mobile-tablet", "SKU-DK-007", "/products/galaxy-tab-s8-plus", "https://cdn.dummyjson.com/product-images/tablets/samsung-galaxy-tab-s8-plus-grey/1.webp", 4.7, "سامسونج جالاكسي تاب S8 بلس — رمادي", "Samsung Galaxy Tab S8 Plus Grey", "29099", "29099", "", "", "أو 4٬850 ج.م/شهر على 6 شهور بدون فوائد", "or 4850 EGP/month for 6 months, interest free", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "موبايلات وتابلت", "Mobiles & tablets", "", "", false, 7),
			new ProdSeed("mobile-tablet", "SKU-DK-008", "/products/galaxy-tab-white", "https://cdn.dummyjson.com/product-images/tablets/samsung-galaxy-tab-white/1.webp", 3.7, "سامسونج جالاكسي تاب — أبيض", "Samsung Galaxy Tab White", "16949", "16949", "", "", "أو 2٬825 ج.م/شهر على 6 شهور بدون فوائد", "or 2825 EGP/month for 6 months, interest free", "", "", "موبايلات وتابلت", "Mobiles & tablets", "", "", false, 8),
			new ProdSeed("mobile-tablet", "SKU-DK-009", "/products/galaxy-s7", "https://cdn.dummyjson.com/product-images/smartphones/samsung-galaxy-s7/1.webp", 3.3, "سامسونج جالاكسي S7 — 32 جيجا", "Samsung Galaxy S7", "14549", "19409", "خصم 25٪", "-25%", "أو 2٬425 ج.م/شهر على 6 شهور بدون فوائد", "or 2425 EGP/month for 6 months, interest free", "", "", "موبايلات وتابلت", "Mobiles & tablets", "", "", false, 9),
			new ProdSeed("mobile-tablet", "SKU-DK-010", "/products/oppo-a57", "https://cdn.dummyjson.com/product-images/smartphones/oppo-a57/1.webp", 3.9, "أوبو A57 — 64 جيجا", "Oppo A57", "12099", "13449", "خصم 10٪", "-10%", "أو 2٬015 ج.م/شهر على 6 شهور بدون فوائد", "or 2015 EGP/month for 6 months, interest free", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "موبايلات وتابلت", "Mobiles & tablets", "", "", false, 10),
			new ProdSeed("computer", "SKU-DK-011", "/products/macbook-pro-14", "https://cdn.dummyjson.com/product-images/laptops/apple-macbook-pro-14-inch-space-grey/1.webp", 3.6, "ماك بوك برو 14 بوصة — M1 برو، رمادي", "Apple MacBook Pro 14 Inch Space Grey", "96999", "114129", "خصم 15٪", "-15%", "أو 16٬165 ج.م/شهر على 6 شهور بدون فوائد", "or 16165 EGP/month for 6 months, interest free", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", true, 11),
			new ProdSeed("computer", "SKU-DK-012", "/products/asus-zenbook-pro", "https://cdn.dummyjson.com/product-images/laptops/asus-zenbook-pro-dual-screen-laptop/1.webp", 4.0, "أسوس زين بوك برو — شاشتين، i7", "Asus Zenbook Pro Dual Screen Laptop", "87299", "97009", "خصم 10٪", "-10%", "أو 14٬550 ج.م/شهر على 6 شهور بدون فوائد", "or 14550 EGP/month for 6 months, interest free", "", "", "كمبيوتر ولابتوب", "Computers & laptops", "", "", true, 12),
			new ProdSeed("computer", "SKU-DK-013", "/products/huawei-matebook-x-pro", "https://cdn.dummyjson.com/product-images/laptops/huawei-matebook-x-pro/1.webp", 5.0, "هواوي ميت بوك X برو — i7، 16 جيجا", "Huawei Matebook X Pro", "67899", "67899", "", "", "أو 11٬315 ج.م/شهر على 6 شهور بدون فوائد", "or 11315 EGP/month for 6 months, interest free", "", "", "كمبيوتر ولابتوب", "Computers & laptops", "", "", false, 13),
			new ProdSeed("computer", "SKU-DK-014", "/products/lenovo-yoga-920", "https://cdn.dummyjson.com/product-images/laptops/lenovo-yoga-920/1.webp", 2.9, "لينوفو يوجا 920 — i7، شاشة لمس", "Lenovo Yoga 920", "53349", "71139", "خصم 25٪", "-25%", "أو 8٬890 ج.م/شهر على 6 شهور بدون فوائد", "or 8890 EGP/month for 6 months, interest free", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "كمبيوتر ولابتوب", "Computers & laptops", "", "", false, 14),
			new ProdSeed("computer", "SKU-DK-015", "/products/dell-xps-13", "https://cdn.dummyjson.com/product-images/laptops/new-dell-xps-13-9300-laptop/1.webp", 2.7, "ديل XPS 13 — i7، 512 جيجا", "New DELL XPS 13 9300 Laptop", "72749", "72749", "", "", "أو 12٬125 ج.م/شهر على 6 شهور بدون فوائد", "or 12125 EGP/month for 6 months, interest free", "", "", "وصل حديثاً", "New arrival", "", "", false, 15),
			new ProdSeed("electronics", "SKU-DK-016", "/products/airpods-wireless", "https://cdn.dummyjson.com/product-images/mobile-accessories/apple-airpods/1.webp", 4.2, "سماعة إيربودز لاسلكية — أبيض", "Apple Airpods", "6299", "7879", "خصم 20٪", "-20%", "أو 1٬050 ج.م/شهر على 6 شهور بدون فوائد", "or 1050 EGP/month for 6 months, interest free", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "اختيار دكان", "Dakkan pick", "", "", true, 16),
			new ProdSeed("electronics", "SKU-DK-017", "/products/airpods-max-silver", "https://cdn.dummyjson.com/product-images/mobile-accessories/apple-airpods-max-silver/1.webp", 3.5, "إيربودز ماكس — فضي", "Apple AirPods Max Silver", "26649", "29619", "خصم 10٪", "-10%", "أو 4٬440 ج.م/شهر على 6 شهور بدون فوائد", "or 4440 EGP/month for 6 months, interest free", "", "", "إلكترونيات وصوتيات", "Electronics & audio", "", "", true, 17),
			new ProdSeed("electronics", "SKU-DK-018", "/products/homepod-mini", "https://cdn.dummyjson.com/product-images/mobile-accessories/apple-homepod-mini-cosmic-grey/1.webp", 4.6, "هوم بود ميني — رمادي", "Apple HomePod Mini Cosmic Grey", "4849", "4849", "", "", "أو 810 ج.م/شهر على 6 شهور بدون فوائد", "or 810 EGP/month for 6 months, interest free", "", "", "إلكترونيات وصوتيات", "Electronics & audio", "", "", false, 18),
			new ProdSeed("electronics", "SKU-DK-019", "/products/amazon-echo-plus", "https://cdn.dummyjson.com/product-images/mobile-accessories/amazon-echo-plus/1.webp", 5.0, "أمازون إيكو بلس — سماعة ذكية", "Amazon Echo Plus", "4849", "6479", "خصم 25٪", "-25%", "أو 810 ج.م/شهر على 6 شهور بدون فوائد", "or 810 EGP/month for 6 months, interest free", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "إلكترونيات وصوتيات", "Electronics & audio", "", "", false, 19),
			new ProdSeed("electronics", "SKU-DK-020", "/products/beats-flex", "https://cdn.dummyjson.com/product-images/mobile-accessories/beats-flex-wireless-earphones/1.webp", 4.2, "بيتس فليكس — سماعة رقبة لاسلكية", "Beats Flex Wireless Earphones", "2399", "2399", "", "", "", "", "", "", "إلكترونيات وصوتيات", "Electronics & audio", "", "", false, 20),
			new ProdSeed("electronics", "SKU-DK-021", "/products/apple-watch-series-4", "https://cdn.dummyjson.com/product-images/mobile-accessories/apple-watch-series-4-gold/1.webp", 2.7, "ساعة أبل سيريس 4 — ذهبي", "Apple Watch Series 4 Gold", "16949", "18839", "خصم 10٪", "-10%", "أو 2٬825 ج.م/شهر على 6 شهور بدون فوائد", "or 2825 EGP/month for 6 months, interest free", "", "", "إلكترونيات وصوتيات", "Electronics & audio", "", "", false, 21),
			new ProdSeed("electronics", "SKU-DK-022", "/products/airpower-wireless-charger", "https://cdn.dummyjson.com/product-images/mobile-accessories/apple-airpower-wireless-charger/1.webp", 3.7, "شاحن لاسلكي AirPower", "Apple Airpower Wireless Charger", "3899", "3899", "", "", "أو 650 ج.م/شهر على 6 شهور بدون فوائد", "or 650 EGP/month for 6 months, interest free", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "إلكترونيات وصوتيات", "Electronics & audio", "", "", false, 22),
			new ProdSeed("electronics", "SKU-DK-023", "/products/magsafe-battery-pack", "https://cdn.dummyjson.com/product-images/mobile-accessories/apple-magsafe-battery-pack/1.webp", 3.6, "بطارية ماج سيف — 1460 مللي أمبير", "Apple MagSafe Battery Pack", "4849", "4849", "", "", "أو 810 ج.م/شهر على 6 شهور بدون فوائد", "or 810 EGP/month for 6 months, interest free", "", "", "إلكترونيات وصوتيات", "Electronics & audio", "", "", false, 23),
			new ProdSeed("kitchen", "SKU-DK-024", "/products/microwave-oven-20l", "https://cdn.dummyjson.com/product-images/kitchen-accessories/microwave-oven/1.webp", 4.8, "ميكروويف 20 لتر — 700 وات، أسود", "Microwave Oven", "4349", "5449", "خصم 20٪", "-20%", "أو 725 ج.م/شهر على 6 شهور بدون فوائد", "or 725 EGP/month for 6 months, interest free", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "اختيار دكان", "Dakkan pick", "", "", true, 24),
			new ProdSeed("kitchen", "SKU-DK-025", "/products/blender-15l", "https://cdn.dummyjson.com/product-images/kitchen-accessories/boxed-blender/1.webp", 4.6, "خلاط كهربائي 1.5 لتر — 500 وات", "Boxed Blender", "1949", "2179", "خصم 10٪", "-10%", "", "", "", "", "مطبخ وأدوات طعام", "Kitchen & dining", "", "", true, 25),
			new ProdSeed("kitchen", "SKU-DK-026", "/products/hand-blender-400w", "https://cdn.dummyjson.com/product-images/kitchen-accessories/hand-blender/1.webp", 3.9, "خلاط يدوي 400 وات مع ملحقات", "Hand Blender", "1699", "1699", "", "", "", "", "", "", "مطبخ وأدوات طعام", "Kitchen & dining", "", "", false, 26),
			new ProdSeed("kitchen", "SKU-DK-027", "/products/electric-stove-2-burner", "https://cdn.dummyjson.com/product-images/kitchen-accessories/electric-stove/1.webp", 4.1, "بوتاجاز كهربائي محمول — لوحين", "Electric Stove", "2399", "3209", "خصم 25٪", "-25%", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "مطبخ وأدوات طعام", "Kitchen & dining", "", "", false, 27),
			new ProdSeed("kitchen", "SKU-DK-028", "/products/carbon-steel-wok-30", "https://cdn.dummyjson.com/product-images/kitchen-accessories/carbon-steel-wok/1.webp", 4.0, "طاسة ووك ستانلس 30 سم", "Carbon Steel Wok", "1449", "1449", "", "", "", "", "", "", "مطبخ وأدوات طعام", "Kitchen & dining", "", "", false, 28),
			new ProdSeed("kitchen", "SKU-DK-029", "/products/steel-pot-glass-lid-5l", "https://cdn.dummyjson.com/product-images/kitchen-accessories/silver-pot-with-glass-cap/1.webp", 3.2, "حلة ستانلس بغطاء زجاجي 5 لتر", "Silver Pot With Glass Cap", "1949", "2179", "خصم 10٪", "-10%", "", "", "", "", "مطبخ وأدوات طعام", "Kitchen & dining", "", "", false, 29),
			new ProdSeed("kitchen", "SKU-DK-030", "/products/chef-knife-8", "https://cdn.dummyjson.com/product-images/kitchen-accessories/knife/1.webp", 3.3, "سكين شيف ألماني 8 بوصة", "Knife", "726", "726", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "مطبخ وأدوات طعام", "Kitchen & dining", "", "", false, 30),
			new ProdSeed("kitchen", "SKU-DK-031", "/products/spice-rack-wood-12", "https://cdn.dummyjson.com/product-images/kitchen-accessories/spice-rack/1.webp", 4.9, "منظّم توابل خشبي — 12 برطمان", "Spice Rack", "969", "969", "", "", "", "", "", "", "وصل حديثاً", "New arrival", "", "", false, 31),
			new ProdSeed("kitchen", "SKU-DK-032", "/products/chopping-board-sesame", "https://cdn.dummyjson.com/product-images/kitchen-accessories/chopping-board/1.webp", 3.7, "لوح تقطيع خشب السمسم", "Chopping Board", "629", "849", "خصم 25٪", "-25%", "", "", "", "", "مطبخ وأدوات طعام", "Kitchen & dining", "", "", false, 32),
			new ProdSeed("kitchen", "SKU-DK-033", "/products/nonstick-pan-26", "https://cdn.dummyjson.com/product-images/kitchen-accessories/pan/1.webp", 2.8, "طاسة مانعة للالتصاق 26 سم", "Pan", "1199", "1339", "خصم 10٪", "-10%", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "مطبخ وأدوات طعام", "Kitchen & dining", "", "", false, 33),
			new ProdSeed("home-decor", "SKU-DK-034", "/products/sofa-3-seats-beige", "https://cdn.dummyjson.com/product-images/furniture/annibale-colombo-sofa/1.webp", 3.9, "كنبة 3 مقاعد — قماش بيج", "Annibale Colombo Sofa", "121249", "151569", "خصم 20٪", "-20%", "أو 20٬210 ج.م/شهر على 6 شهور بدون فوائد", "or 20210 EGP/month for 6 months, interest free", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "اختيار دكان", "Dakkan pick", "", "", true, 34),
			new ProdSeed("home-decor", "SKU-DK-035", "/products/wooden-bed-king", "https://cdn.dummyjson.com/product-images/furniture/annibale-colombo-bed/1.webp", 4.8, "سرير خشبي — مقاس كينج", "Annibale Colombo Bed", "92149", "102399", "خصم 10٪", "-10%", "أو 15٬360 ج.م/شهر على 6 شهور بدون فوائد", "or 15360 EGP/month for 6 months, interest free", "", "", "بيت وديكور", "Home & decor", "", "", true, 35),
			new ProdSeed("home-decor", "SKU-DK-036", "/products/bedside-table-cherry", "https://cdn.dummyjson.com/product-images/furniture/bedside-table-african-cherry/1.webp", 2.9, "تسريحة سرير خشب كرز", "Bedside Table African Cherry", "14549", "14549", "", "", "أو 2٬425 ج.م/شهر على 6 شهور بدون فوائد", "or 2425 EGP/month for 6 months, interest free", "", "", "بيت وديكور", "Home & decor", "", "", false, 36),
			new ProdSeed("home-decor", "SKU-DK-037", "/products/office-chair-leather", "https://cdn.dummyjson.com/product-images/furniture/knoll-saarinen-executive-conference-chair/1.webp", 4.9, "كرسي مكتبي جلد — أسود", "Knoll Saarinen Executive Conference Chair", "24249", "32339", "خصم 25٪", "-25%", "أو 4٬040 ج.م/شهر على 6 شهور بدون فوائد", "or 4040 EGP/month for 6 months, interest free", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "بيت وديكور", "Home & decor", "", "", false, 37),
			new ProdSeed("home-decor", "SKU-DK-038", "/products/bathroom-sink-mirror", "https://cdn.dummyjson.com/product-images/furniture/wooden-bathroom-sink-with-mirror/1.webp", 3.6, "حوض حمام مع مرآة — أبيض", "Wooden Bathroom Sink With Mirror", "38799", "38799", "", "", "أو 6٬465 ج.م/شهر على 6 شهور بدون فوائد", "or 6465 EGP/month for 6 months, interest free", "", "", "بيت وديكور", "Home & decor", "", "", false, 38),
			new ProdSeed("home-decor", "SKU-DK-039", "/products/table-lamp-brass", "https://cdn.dummyjson.com/product-images/home-decoration/table-lamp/1.webp", 3.5, "أباجورة طاولة نحاسية", "Table Lamp", "2399", "2679", "خصم 10٪", "-10%", "", "", "", "", "وصل حديثاً", "New arrival", "", "", false, 39),
			new ProdSeed("home-decor", "SKU-DK-040", "/products/decorative-plant-90", "https://cdn.dummyjson.com/product-images/home-decoration/house-showpiece-plant/1.webp", 4.7, "نبات زينة صناعي — 90 سم", "House Showpiece Plant", "1949", "1949", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "بيت وديكور", "Home & decor", "", "", false, 40),
			new ProdSeed("home-decor", "SKU-DK-041", "/products/ceramic-plant-pot-25", "https://cdn.dummyjson.com/product-images/home-decoration/plant-pot/1.webp", 3.0, "أصيص سيراميك — 25 سم", "Plant Pot", "726", "726", "", "", "", "", "", "", "بيت وديكور", "Home & decor", "", "", false, 41),
			new ProdSeed("home-decor", "SKU-DK-042", "/products/wooden-swing-chair", "https://cdn.dummyjson.com/product-images/home-decoration/decoration-swing/1.webp", 3.2, "كرسي هزاز خشبي", "Decoration Swing", "2899", "3879", "خصم 25٪", "-25%", "", "", "", "", "بيت وديكور", "Home & decor", "", "", false, 42),
			new ProdSeed("home-decor", "SKU-DK-043", "/products/family-photo-frame-12", "https://cdn.dummyjson.com/product-images/home-decoration/family-tree-photo-frame/1.webp", 4.5, "برواز شجرة العائلة — 12 صورة", "Family Tree Photo Frame", "1449", "1619", "خصم 10٪", "-10%", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "بيت وديكور", "Home & decor", "", "", false, 43),
			new ProdSeed("health-beauty", "SKU-DK-044", "/products/ck-one-200ml", "https://cdn.dummyjson.com/product-images/fragrances/calvin-klein-ck-one/1.webp", 4.4, "عطر CK One — 200 مل", "Calvin Klein CK One", "2399", "2399", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "صحة وجمال", "Health & beauty", "", "", true, 44),
			new ProdSeed("health-beauty", "SKU-DK-045", "/products/coco-noir-100ml", "https://cdn.dummyjson.com/product-images/fragrances/chanel-coco-noir-eau-de/1.webp", 4.3, "عطر كوكو نوار شانيل — 100 مل", "Chanel Coco Noir Eau De", "6299", "7879", "خصم 20٪", "-20%", "أو 1٬050 ج.م/شهر على 6 شهور بدون فوائد", "or 1050 EGP/month for 6 months, interest free", "", "", "اختيار دكان", "Dakkan pick", "", "", true, 45),
			new ProdSeed("health-beauty", "SKU-DK-046", "/products/dior-jadore-100ml", "https://cdn.dummyjson.com/product-images/fragrances/dior-j%27adore/1.webp", 3.8, "عطر ديور جادور — 100 مل", "Dior J'adore", "4349", "4349", "", "", "أو 725 ج.م/شهر على 6 شهور بدون فوائد", "or 725 EGP/month for 6 months, interest free", "", "", "صحة وجمال", "Health & beauty", "", "", false, 46),
			new ProdSeed("health-beauty", "SKU-DK-047", "/products/gucci-bloom-100ml", "https://cdn.dummyjson.com/product-images/fragrances/gucci-bloom-eau-de/1.webp", 2.7, "عطر جوتشي بلوم — 100 مل", "Gucci Bloom Eau de", "3899", "5209", "خصم 25٪", "-25%", "أو 650 ج.م/شهر على 6 شهور بدون فوائد", "or 650 EGP/month for 6 months, interest free", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "صحة وجمال", "Health & beauty", "", "", false, 47),
			new ProdSeed("health-beauty", "SKU-DK-048", "/products/essence-mascara", "https://cdn.dummyjson.com/product-images/beauty/essence-mascara-lash-princess/1.webp", 2.6, "ماسكارا إيسنس — أسود", "Essence Mascara Lash Princess", "484", "484", "", "", "", "", "", "", "صحة وجمال", "Health & beauty", "", "", false, 48),
			new ProdSeed("health-beauty", "SKU-DK-049", "/products/eyeshadow-palette-12", "https://cdn.dummyjson.com/product-images/beauty/eyeshadow-palette-with-mirror/1.webp", 2.9, "باليت ظلال عيون مع مرآة — 12 لون", "Eyeshadow Palette with Mirror", "969", "1089", "خصم 10٪", "-10%", "", "", "", "", "وصل حديثاً", "New arrival", "", "", false, 49),
			new ProdSeed("health-beauty", "SKU-DK-050", "/products/red-lipstick-matte", "https://cdn.dummyjson.com/product-images/beauty/red-lipstick/1.webp", 4.4, "أحمر شفاه مطفي — أحمر", "Red Lipstick", "629", "629", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "صحة وجمال", "Health & beauty", "", "", false, 50),
			new ProdSeed("health-beauty", "SKU-DK-051", "/products/olay-body-wash-700", "https://cdn.dummyjson.com/product-images/skin-care/olay-ultra-moisture-shea-butter-body-wash/1.webp", 4.5, "غسول جسم أولاي — 700 مل", "Olay Ultra Moisture Shea Butter Body Wash", "629", "629", "", "", "", "", "", "", "صحة وجمال", "Health & beauty", "", "", false, 51),
			new ProdSeed("health-beauty", "SKU-DK-052", "/products/vaseline-lotion-400", "https://cdn.dummyjson.com/product-images/skin-care/vaseline-men-body-and-face-lotion/1.webp", 3.2, "لوشن فازلين للرجال — 400 مل", "Vaseline Men Body and Face Lotion", "484", "659", "خصم 25٪", "-25%", "", "", "", "", "صحة وجمال", "Health & beauty", "", "", false, 52),
			new ProdSeed("health-beauty", "SKU-DK-053", "/products/hand-soap-500", "https://cdn.dummyjson.com/product-images/skin-care/attitude-super-leaves-hand-soap/1.webp", 3.2, "صابون يدين أتيتيود — 500 مل", "Attitude Super Leaves Hand Soap", "435", "489", "خصم 10٪", "-10%", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "صحة وجمال", "Health & beauty", "", "", false, 53),
			new ProdSeed("accessories", "SKU-DK-054", "/products/rolex-datejust", "https://cdn.dummyjson.com/product-images/mens-watches/rolex-datejust/1.webp", 3.7, "ساعة رولكس ديتجست — ستانلس ستيل", "Rolex Datejust", "533499", "533499", "", "", "أو 88٬915 ج.م/شهر على 6 شهور بدون فوائد", "or 88915 EGP/month for 6 months, interest free", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "ساعات وإكسسوارات", "Watches & accessories", "", "", true, 54),
			new ProdSeed("accessories", "SKU-DK-055", "/products/longines-master", "https://cdn.dummyjson.com/product-images/mens-watches/longines-master-collection/1.webp", 3.9, "لونجين ماستر كوليكشن — سوار جلد", "Longines Master Collection", "72749", "80839", "خصم 10٪", "-10%", "أو 12٬125 ج.م/شهر على 6 شهور بدون فوائد", "or 12125 EGP/month for 6 months, interest free", "", "", "ساعات وإكسسوارات", "Watches & accessories", "", "", true, 55),
			new ProdSeed("accessories", "SKU-DK-056", "/products/rolex-submariner", "https://cdn.dummyjson.com/product-images/mens-watches/rolex-submariner-watch/1.webp", 2.7, "ساعة رولكس سابمارينر — أسود", "Rolex Submariner Watch", "678999", "798829", "خصم 15٪", "-15%", "أو 113٬165 ج.م/شهر على 6 شهور بدون فوائد", "or 113165 EGP/month for 6 months, interest free", "", "", "الأكثر مبيعاً", "Best seller", "", "", false, 56),
			new ProdSeed("accessories", "SKU-DK-057", "/products/womens-wrist-watch", "https://cdn.dummyjson.com/product-images/womens-watches/women%27s-wrist-watch/1.webp", 3.5, "ساعة يد نسائية — سوار معدن", "Women's Wrist Watch", "6299", "8409", "خصم 25٪", "-25%", "أو 1٬050 ج.م/شهر على 6 شهور بدون فوائد", "or 1050 EGP/month for 6 months, interest free", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "ساعات وإكسسوارات", "Watches & accessories", "", "", false, 57),
			new ProdSeed("accessories", "SKU-DK-058", "/products/gold-watch-women", "https://cdn.dummyjson.com/product-images/womens-watches/watch-gold-for-women/1.webp", 4.2, "ساعة نسائية ذهبية", "Watch Gold for Women", "38799", "38799", "", "", "أو 6٬465 ج.م/شهر على 6 شهور بدون فوائد", "or 6465 EGP/month for 6 months, interest free", "", "", "ساعات وإكسسوارات", "Watches & accessories", "", "", false, 58),
			new ProdSeed("accessories", "SKU-DK-059", "/products/black-sunglasses", "https://cdn.dummyjson.com/product-images/sunglasses/black-sun-glasses/1.webp", 4.4, "نظارة شمس سوداء كلاسيك", "Black Sun Glasses", "1449", "1619", "خصم 10٪", "-10%", "", "", "", "", "ساعات وإكسسوارات", "Watches & accessories", "", "", false, 59),
			new ProdSeed("accessories", "SKU-DK-060", "/products/classic-sunglasses-brown", "https://cdn.dummyjson.com/product-images/sunglasses/classic-sun-glasses/1.webp", 3.9, "نظارة شمس كلاسيكية — بني", "Classic Sun Glasses", "1199", "1199", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "ساعات وإكسسوارات", "Watches & accessories", "", "", false, 60),
			new ProdSeed("accessories", "SKU-DK-061", "/products/blue-handbag", "https://cdn.dummyjson.com/product-images/womens-bags/blue-women%27s-handbag/1.webp", 2.9, "شنطة يد نسائية — أزرق", "Blue Women's Handbag", "2399", "2399", "", "", "", "", "", "", "ساعات وإكسسوارات", "Watches & accessories", "", "", false, 61),
			new ProdSeed("accessories", "SKU-DK-062", "/products/prada-handbag", "https://cdn.dummyjson.com/product-images/womens-bags/prada-women-bag/1.webp", 2.7, "شنطة برادا جلد — أسود", "Prada Women Bag", "29099", "38809", "خصم 25٪", "-25%", "أو 4٬850 ج.م/شهر على 6 شهور بدون فوائد", "or 4850 EGP/month for 6 months, interest free", "", "", "ساعات وإكسسوارات", "Watches & accessories", "", "", false, 62),
			new ProdSeed("accessories", "SKU-DK-063", "/products/green-crystal-earring", "https://cdn.dummyjson.com/product-images/womens-jewellery/green-crystal-earring/1.webp", 4.0, "حلق كريستال أخضر", "Green Crystal Earring", "1449", "1619", "خصم 10٪", "-10%", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "ساعات وإكسسوارات", "Watches & accessories", "", "", false, 63),
			new ProdSeed("sports", "SKU-DK-064", "/products/tennis-racket-pro", "https://cdn.dummyjson.com/product-images/sports-accessories/tennis-racket/1.webp", 4.0, "مضرب تنس احترافي", "Tennis Racket", "2399", "2399", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "رياضة وخارج البيت", "Sports & outdoors", "", "", true, 64),
			new ProdSeed("sports", "SKU-DK-065", "/products/basketball-size-7", "https://cdn.dummyjson.com/product-images/sports-accessories/basketball/1.webp", 4.7, "كرة سلة مقاس 7", "Basketball", "726", "819", "خصم 10٪", "-10%", "", "", "", "", "رياضة وخارج البيت", "Sports & outdoors", "", "", true, 65),
			new ProdSeed("sports", "SKU-DK-066", "/products/football-size-5", "https://cdn.dummyjson.com/product-images/sports-accessories/football/1.webp", 3.3, "كرة قدم مقاس 5", "Football", "872", "872", "", "", "", "", "", "", "رياضة وخارج البيت", "Sports & outdoors", "", "", false, 66),
			new ProdSeed("sports", "SKU-DK-067", "/products/volleyball-official", "https://cdn.dummyjson.com/product-images/sports-accessories/volleyball/1.webp", 3.8, "كرة طائرة قانونية", "Volleyball", "581", "779", "خصم 25٪", "-25%", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "رياضة وخارج البيت", "Sports & outdoors", "", "", false, 67),
			new ProdSeed("sports", "SKU-DK-068", "/products/baseball-glove", "https://cdn.dummyjson.com/product-images/sports-accessories/baseball-glove/1.webp", 4.0, "جوانتيك كرة بيسبول", "Baseball Glove", "1199", "1199", "", "", "", "", "", "", "رياضة وخارج البيت", "Sports & outdoors", "", "", false, 68),
			new ProdSeed("sports", "SKU-DK-069", "/products/golf-iron-7", "https://cdn.dummyjson.com/product-images/sports-accessories/iron-golf/1.webp", 4.4, "مضرب جولف حديد 7", "Iron Golf", "2399", "2679", "خصم 10٪", "-10%", "", "", "", "", "رياضة وخارج البيت", "Sports & outdoors", "", "", false, 69),
			new ProdSeed("sports", "SKU-DK-070", "/products/shuttlecock-12", "https://cdn.dummyjson.com/product-images/sports-accessories/feather-shuttlecock/1.webp", 2.9, "ريشة بادمنتون — 12 قطعة", "Feather Shuttlecock", "290", "290", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "رياضة وخارج البيت", "Sports & outdoors", "", "", false, 70),
			new ProdSeed("sports", "SKU-DK-071", "/products/tennis-balls-3", "https://cdn.dummyjson.com/product-images/sports-accessories/tennis-ball/1.webp", 4.1, "كرات تنس — 3 كرات", "Tennis Ball", "338", "338", "", "", "", "", "", "", "رياضة وخارج البيت", "Sports & outdoors", "", "", false, 71),
			new ProdSeed("offers", "SKU-DK-072", "/products/iphone-6-32", "https://cdn.dummyjson.com/product-images/smartphones/iphone-6/1.webp", 3.4, "آيفون 6 — 32 جيجا", "iPhone 6", "14549", "20789", "خصم 30٪", "-30%", "أو 2٬425 ج.م/شهر على 6 شهور بدون فوائد", "or 2425 EGP/month for 6 months, interest free", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "عروض الأسبوع", "Weekly offers", "عرض اليوم", "Deal of the day", true, 72),
			new ProdSeed("offers", "SKU-DK-073", "/products/oppo-k1", "https://cdn.dummyjson.com/product-images/smartphones/oppo-k1/1.webp", 4.2, "أوبو K1 — 64 جيجا", "Oppo K1", "14549", "19409", "خصم 25٪", "-25%", "أو 2٬425 ج.م/شهر على 6 شهور بدون فوائد", "or 2425 EGP/month for 6 months, interest free", "", "", "عروض الأسبوع", "Weekly offers", "", "", true, 73),
			new ProdSeed("offers", "SKU-DK-074", "/products/realme-x", "https://cdn.dummyjson.com/product-images/smartphones/realme-x/1.webp", 3.7, "ريلمي X — 64 جيجا", "Realme X", "14549", "22389", "خصم 35٪", "-35%", "أو 2٬425 ج.م/شهر على 6 شهور بدون فوائد", "or 2425 EGP/month for 6 months, interest free", "", "", "عروض الأسبوع", "Weekly offers", "عرض اليوم", "Deal of the day", false, 74),
			new ProdSeed("offers", "SKU-DK-075", "/products/realme-xt", "https://cdn.dummyjson.com/product-images/smartphones/realme-xt/1.webp", 4.6, "ريلمي XT — 128 جيجا", "Realme XT", "16949", "21199", "خصم 20٪", "-20%", "أو 2٬825 ج.م/شهر على 6 شهور بدون فوائد", "or 2825 EGP/month for 6 months, interest free", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "عروض الأسبوع", "Weekly offers", "", "", false, 75),
			new ProdSeed("offers", "SKU-DK-076", "/products/galaxy-s8", "https://cdn.dummyjson.com/product-images/smartphones/samsung-galaxy-s8/1.webp", 4.4, "سامسونج جالاكسي S8 — 64 جيجا", "Samsung Galaxy S8", "24249", "34649", "خصم 30٪", "-30%", "أو 4٬040 ج.م/شهر على 6 شهور بدون فوائد", "or 4040 EGP/month for 6 months, interest free", "", "", "عروض الأسبوع", "Weekly offers", "عرض اليوم", "Deal of the day", false, 76),
			new ProdSeed("offers", "SKU-DK-077", "/products/vivo-v9", "https://cdn.dummyjson.com/product-images/smartphones/vivo-v9/1.webp", 3.6, "فيفو V9 — 64 جيجا", "Vivo V9", "14549", "19409", "خصم 25٪", "-25%", "أو 2٬425 ج.م/شهر على 6 شهور بدون فوائد", "or 2425 EGP/month for 6 months, interest free", "", "", "عروض الأسبوع", "Weekly offers", "", "", false, 77),
			new ProdSeed("offers", "SKU-DK-078", "/products/vivo-x21", "https://cdn.dummyjson.com/product-images/smartphones/vivo-x21/1.webp", 4.3, "فيفو X21 — 128 جيجا", "Vivo X21", "24249", "37319", "خصم 35٪", "-35%", "أو 4٬040 ج.م/شهر على 6 شهور بدون فوائد", "or 4040 EGP/month for 6 months, interest free", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "عروض الأسبوع", "Weekly offers", "عرض اليوم", "Deal of the day", false, 78),
			new ProdSeed("offers", "SKU-DK-079", "/products/party-glasses", "https://cdn.dummyjson.com/product-images/sunglasses/party-glasses/1.webp", 2.8, "نظارة شمس للسهرات", "Party Glasses", "969", "1219", "خصم 20٪", "-20%", "", "", "", "", "عروض الأسبوع", "Weekly offers", "", "", false, 79),
			new ProdSeed("offers", "SKU-DK-080", "/products/sunglasses-polarized", "https://cdn.dummyjson.com/product-images/sunglasses/sunglasses/1.webp", 3.0, "نظارة شمس بولارايزد", "Sunglasses", "1099", "1479", "خصم 25٪", "-25%", "", "", "", "", "عروض الأسبوع", "Weekly offers", "", "", false, 80),
			new ProdSeed("offers", "SKU-DK-081", "/products/heshe-leather-bag", "https://cdn.dummyjson.com/product-images/womens-bags/heshe-women%27s-leather-bag/1.webp", 4.9, "شنطة هاشيه جلد — بني", "Heshe Women's Leather Bag", "6299", "9009", "خصم 30٪", "-30%", "أو 1٬050 ج.م/شهر على 6 شهور بدون فوائد", "or 1050 EGP/month for 6 months, interest free", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "عروض الأسبوع", "Weekly offers", "عرض اليوم", "Deal of the day", false, 81));

	static final List<SlideSeed> SLIDES = List.of(
			new SlideSeed("https://cdn.dummyjson.com/product-images/furniture/annibale-colombo-sofa/1.webp", "بيتك يستحق الأحسن", "Your home deserves better", "أثاث وديكور مختار بعناية، وتوصيل لحد باب البيت.", "Hand-picked furniture and decor, delivered to your door.", "تسوّق البيت", "Shop home", "/c/home-decor", 1),
			new SlideSeed("https://cdn.dummyjson.com/product-images/kitchen-accessories/microwave-oven/1.webp", "مطبخك أسهل وأسرع", "A kitchen that works harder", "أجهزة وأدوات مطبخ توفّر وقتك كل يوم.", "Appliances and tools that save you time every day.", "تسوّق المطبخ", "Shop kitchen", "/c/kitchen", 2),
			new SlideSeed("https://cdn.dummyjson.com/product-images/laptops/apple-macbook-pro-14-inch-space-grey/1.webp", "تقنية بين إيديك", "Tech in your hands", "لابتوبات وموبايلات بأسعار وضمان معتمد.", "Laptops and phones with warranty and fair prices.", "تسوّق التقنية", "Shop tech", "/c/computer", 3));

	static final List<TileSeed> TILES = List.of(
			new TileSeed("mobile-tablet", "https://cdn.dummyjson.com/product-images/smartphones/iphone-13-pro/1.webp", "موبايلات وتابلت", "Mobiles & tablets", 1),
			new TileSeed("computer", "https://cdn.dummyjson.com/product-images/laptops/apple-macbook-pro-14-inch-space-grey/1.webp", "كمبيوتر ولابتوب", "Computers & laptops", 2),
			new TileSeed("electronics", "https://cdn.dummyjson.com/product-images/mobile-accessories/apple-airpods/1.webp", "إلكترونيات وصوتيات", "Electronics & audio", 3),
			new TileSeed("kitchen", "https://cdn.dummyjson.com/product-images/kitchen-accessories/microwave-oven/1.webp", "مطبخ وأدوات طعام", "Kitchen & dining", 4),
			new TileSeed("home-decor", "https://cdn.dummyjson.com/product-images/furniture/annibale-colombo-sofa/1.webp", "بيت وديكور", "Home & decor", 5),
			new TileSeed("health-beauty", "https://cdn.dummyjson.com/product-images/fragrances/calvin-klein-ck-one/1.webp", "صحة وجمال", "Health & beauty", 6),
			new TileSeed("accessories", "https://cdn.dummyjson.com/product-images/mens-watches/rolex-datejust/1.webp", "ساعات وإكسسوارات", "Watches & accessories", 7),
			new TileSeed("sports", "https://cdn.dummyjson.com/product-images/sports-accessories/tennis-racket/1.webp", "رياضة وخارج البيت", "Sports & outdoors", 8),
			new TileSeed("offers", "https://cdn.dummyjson.com/product-images/smartphones/iphone-6/1.webp", "عروض الأسبوع", "Weekly offers", 9));

	static final List<BannerSeed> BANNERS = List.of(
			new BannerSeed("https://cdn.dummyjson.com/product-images/home-decoration/table-lamp/1.webp", "نوّر ركنك", "Light up your corner", "/c/home-decor", 1),
			new BannerSeed("https://cdn.dummyjson.com/product-images/fragrances/chanel-coco-noir-eau-de/1.webp", "عطور أصلية بخصم ٢٠٪", "Original perfumes, 20% off", "/c/health-beauty", 2));

	@Bean
	@Order(19)
	ApplicationRunner ensureCatalogCategories(CategoryRepository categories) {
		return args -> {
			for (CatSeed c : CATEGORIES) {
				ensureCategory(categories, c.slug(), c.ar(), c.en(), c.order());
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
			ProductRepository products) {
		return args -> {
			if (products.count() > 0) {
				return;
			}
			log.info("Seeding demo catalog");

			java.util.Map<String, Category> bySlug = new java.util.HashMap<>();
			for (CatSeed c : CATEGORIES) {
				bySlug.put(c.slug(), ensureCategory(categories, c.slug(), c.ar(), c.en(), c.order()));
			}

			for (ProdSeed p : PRODUCTS) {
				Category cat = bySlug.get(p.cat());
				if (cat == null) {
					continue;
				}
				Product e = new Product();
				e.setCategory(cat);
				e.setSku(p.sku());
				e.setProductHref(p.href());
				e.setImageUrl(p.img());
				e.setRating(p.rating());
				e.setTitleAr(p.ar());
				e.setTitleEn(p.en());
				e.setCurrentPrice(new BigDecimal(p.price()));
				e.setOriginalPrice(new BigDecimal(p.orig()));
				e.setDiscountPercentAr(p.discAr());
				e.setDiscountPercentEn(p.discEn());
				e.setInstallmentSummaryAr(p.instAr());
				e.setInstallmentSummaryEn(p.instEn());
				e.setPromoFooterAr(p.promoAr());
				e.setPromoFooterEn(p.promoEn());
				e.setCategoryBadgeAr(p.badgeAr());
				e.setCategoryBadgeEn(p.badgeEn());
				e.setSpecialBadgeAr(p.specialAr());
				e.setSpecialBadgeEn(p.specialEn());
				e.setFeaturedOnHome(p.featured());
				e.setHomeSortOrder(p.order());
				e.setActive(true);
				products.save(e);
			}

			for (SlideSeed x : SLIDES) {
				HomeMainSlide e = new HomeMainSlide();
				e.setImageUrl(x.img());
				e.setTitleAr(x.ar());
				e.setTitleEn(x.en());
				e.setSubtitleAr(x.subAr());
				e.setSubtitleEn(x.subEn());
				e.setCtaLabelAr(x.ctaAr());
				e.setCtaLabelEn(x.ctaEn());
				e.setCtaHref(x.href());
				e.setSortOrder(x.order());
				e.setActive(true);
				slides.save(e);
			}

			for (TileSeed x : TILES) {
				HomeCategoryTile e = new HomeCategoryTile();
				e.setSlug(x.slug());
				e.setImageUrl(x.img());
				e.setTitleAr(x.ar());
				e.setTitleEn(x.en());
				e.setSortOrder(x.order());
				e.setActive(true);
				tiles.save(e);
			}

			for (BannerSeed x : BANNERS) {
				MidBanner e = new MidBanner();
				e.setImageUrl(x.img());
				e.setTitleAr(x.ar());
				e.setTitleEn(x.en());
				e.setLinkHref(x.href());
				e.setSortOrder(x.order());
				e.setActive(true);
				mids.save(e);
			}

			log.info("Demo catalog seeded: {} categories, {} products", CATEGORIES.size(), PRODUCTS.size());
		};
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
