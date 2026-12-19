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

	record ProdSeed(String cat, String sku, String href, String img, double rating, int reviews, String ar, String en,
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
			new ProdSeed("mobile-tablet", "SKU-DK-001", "/products/iphone-13-pro", "https://cdn.dummyjson.com/product-images/smartphones/iphone-13-pro/1.webp", 4.1, 174, "آيفون 13 برو — 256 جيجا، رمادي", "iPhone 13 Pro", "53349", "62769", "خصم 15٪", "-15%", "أو 8٬890 ج.م/شهر على 6 شهور بدون فوائد", "or 8890 EGP/month for 6 months, interest free", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", true, 1),
			new ProdSeed("mobile-tablet", "SKU-DK-002", "/products/samsung-galaxy-s10", "https://cdn.dummyjson.com/product-images/smartphones/samsung-galaxy-s10/1.webp", 3.1, 133, "سامسونج جالاكسي S10 — 128 جيجا، أسود", "Samsung Galaxy S10", "33949", "37729", "خصم 10٪", "-10%", "أو 5٬660 ج.م/شهر على 6 شهور بدون فوائد", "or 5660 EGP/month for 6 months, interest free", "", "", "موبايلات وتابلت", "Mobiles & tablets", "", "", true, 2),
			new ProdSeed("mobile-tablet", "SKU-DK-003", "/products/oppo-f19-pro-plus", "https://cdn.dummyjson.com/product-images/smartphones/oppo-f19-pro-plus/1.webp", 3.5, 150, "أوبو F19 برو بلس — 128 جيجا", "Oppo F19 Pro Plus", "19399", "19399", "", "", "أو 3٬235 ج.م/شهر على 6 شهور بدون فوائد", "or 3235 EGP/month for 6 months, interest free", "", "", "موبايلات وتابلت", "Mobiles & tablets", "", "", false, 3),
			new ProdSeed("mobile-tablet", "SKU-DK-004", "/products/realme-c35", "https://cdn.dummyjson.com/product-images/smartphones/realme-c35/1.webp", 4.2, 178, "ريلمي C35 — 64 جيجا، أزرق", "Realme C35", "7249", "9679", "خصم 25٪", "-25%", "أو 1٬210 ج.م/شهر على 6 شهور بدون فوائد", "or 1210 EGP/month for 6 months, interest free", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "وصل حديثاً", "New arrival", "", "", false, 4),
			new ProdSeed("mobile-tablet", "SKU-DK-005", "/products/vivo-s1", "https://cdn.dummyjson.com/product-images/smartphones/vivo-s1/1.webp", 3.5, 150, "فيفو S1 — 128 جيجا", "Vivo S1", "12099", "12099", "", "", "أو 2٬015 ج.م/شهر على 6 شهور بدون فوائد", "or 2015 EGP/month for 6 months, interest free", "", "", "موبايلات وتابلت", "Mobiles & tablets", "", "", false, 5),
			new ProdSeed("mobile-tablet", "SKU-DK-006", "/products/ipad-mini-2021", "https://cdn.dummyjson.com/product-images/tablets/ipad-mini-2021-starlight/1.webp", 3.2, 137, "آيباد ميني 2021 — 64 جيجا، ستارلايت", "iPad Mini 2021 Starlight", "24249", "26949", "خصم 10٪", "-10%", "أو 4٬040 ج.م/شهر على 6 شهور بدون فوائد", "or 4040 EGP/month for 6 months, interest free", "", "", "موبايلات وتابلت", "Mobiles & tablets", "", "", false, 6),
			new ProdSeed("mobile-tablet", "SKU-DK-007", "/products/galaxy-tab-s8-plus", "https://cdn.dummyjson.com/product-images/tablets/samsung-galaxy-tab-s8-plus-grey/1.webp", 4.7, 9, "سامسونج جالاكسي تاب S8 بلس — رمادي", "Samsung Galaxy Tab S8 Plus Grey", "29099", "29099", "", "", "أو 4٬850 ج.م/شهر على 6 شهور بدون فوائد", "or 4850 EGP/month for 6 months, interest free", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "موبايلات وتابلت", "Mobiles & tablets", "", "", false, 7),
			new ProdSeed("mobile-tablet", "SKU-DK-008", "/products/galaxy-tab-white", "https://cdn.dummyjson.com/product-images/tablets/samsung-galaxy-tab-white/1.webp", 3.7, 158, "سامسونج جالاكسي تاب — أبيض", "Samsung Galaxy Tab White", "16949", "16949", "", "", "أو 2٬825 ج.م/شهر على 6 شهور بدون فوائد", "or 2825 EGP/month for 6 months, interest free", "", "", "موبايلات وتابلت", "Mobiles & tablets", "", "", false, 8),
			new ProdSeed("mobile-tablet", "SKU-DK-009", "/products/galaxy-s7", "https://cdn.dummyjson.com/product-images/smartphones/samsung-galaxy-s7/1.webp", 3.3, 141, "سامسونج جالاكسي S7 — 32 جيجا", "Samsung Galaxy S7", "14549", "19409", "خصم 25٪", "-25%", "أو 2٬425 ج.م/شهر على 6 شهور بدون فوائد", "or 2425 EGP/month for 6 months, interest free", "", "", "موبايلات وتابلت", "Mobiles & tablets", "", "", false, 9),
			new ProdSeed("mobile-tablet", "SKU-DK-010", "/products/oppo-a57", "https://cdn.dummyjson.com/product-images/smartphones/oppo-a57/1.webp", 3.9, 166, "أوبو A57 — 64 جيجا", "Oppo A57", "12099", "13449", "خصم 10٪", "-10%", "أو 2٬015 ج.م/شهر على 6 شهور بدون فوائد", "or 2015 EGP/month for 6 months, interest free", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "موبايلات وتابلت", "Mobiles & tablets", "", "", false, 10),
			new ProdSeed("computer", "SKU-DK-011", "/products/macbook-pro-14", "https://cdn.dummyjson.com/product-images/laptops/apple-macbook-pro-14-inch-space-grey/1.webp", 3.6, 154, "ماك بوك برو 14 بوصة — M1 برو، رمادي", "Apple MacBook Pro 14 Inch Space Grey", "96999", "114129", "خصم 15٪", "-15%", "أو 16٬165 ج.م/شهر على 6 شهور بدون فوائد", "or 16165 EGP/month for 6 months, interest free", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", true, 11),
			new ProdSeed("computer", "SKU-DK-012", "/products/asus-zenbook-pro", "https://cdn.dummyjson.com/product-images/laptops/asus-zenbook-pro-dual-screen-laptop/1.webp", 4.0, 170, "أسوس زين بوك برو — شاشتين، i7", "Asus Zenbook Pro Dual Screen Laptop", "87299", "97009", "خصم 10٪", "-10%", "أو 14٬550 ج.م/شهر على 6 شهور بدون فوائد", "or 14550 EGP/month for 6 months, interest free", "", "", "كمبيوتر ولابتوب", "Computers & laptops", "", "", true, 12),
			new ProdSeed("computer", "SKU-DK-013", "/products/huawei-matebook-x-pro", "https://cdn.dummyjson.com/product-images/laptops/huawei-matebook-x-pro/1.webp", 5.0, 21, "هواوي ميت بوك X برو — i7، 16 جيجا", "Huawei Matebook X Pro", "67899", "67899", "", "", "أو 11٬315 ج.م/شهر على 6 شهور بدون فوائد", "or 11315 EGP/month for 6 months, interest free", "", "", "كمبيوتر ولابتوب", "Computers & laptops", "", "", false, 13),
			new ProdSeed("computer", "SKU-DK-014", "/products/lenovo-yoga-920", "https://cdn.dummyjson.com/product-images/laptops/lenovo-yoga-920/1.webp", 2.9, 125, "لينوفو يوجا 920 — i7، شاشة لمس", "Lenovo Yoga 920", "53349", "71139", "خصم 25٪", "-25%", "أو 8٬890 ج.م/شهر على 6 شهور بدون فوائد", "or 8890 EGP/month for 6 months, interest free", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "كمبيوتر ولابتوب", "Computers & laptops", "", "", false, 14),
			new ProdSeed("computer", "SKU-DK-015", "/products/dell-xps-13", "https://cdn.dummyjson.com/product-images/laptops/new-dell-xps-13-9300-laptop/1.webp", 2.7, 117, "ديل XPS 13 — i7، 512 جيجا", "New DELL XPS 13 9300 Laptop", "72749", "72749", "", "", "أو 12٬125 ج.م/شهر على 6 شهور بدون فوائد", "or 12125 EGP/month for 6 months, interest free", "", "", "وصل حديثاً", "New arrival", "", "", false, 15),
			new ProdSeed("electronics", "SKU-DK-016", "/products/airpods-wireless", "https://cdn.dummyjson.com/product-images/mobile-accessories/apple-airpods/1.webp", 4.2, 178, "سماعة إيربودز لاسلكية — أبيض", "Apple Airpods", "6299", "7879", "خصم 20٪", "-20%", "أو 1٬050 ج.م/شهر على 6 شهور بدون فوائد", "or 1050 EGP/month for 6 months, interest free", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "اختيار دكان", "Dakkan pick", "", "", true, 16),
			new ProdSeed("electronics", "SKU-DK-017", "/products/airpods-max-silver", "https://cdn.dummyjson.com/product-images/mobile-accessories/apple-airpods-max-silver/1.webp", 3.5, 150, "إيربودز ماكس — فضي", "Apple AirPods Max Silver", "26649", "29619", "خصم 10٪", "-10%", "أو 4٬440 ج.م/شهر على 6 شهور بدون فوائد", "or 4440 EGP/month for 6 months, interest free", "", "", "إلكترونيات وصوتيات", "Electronics & audio", "", "", true, 17),
			new ProdSeed("electronics", "SKU-DK-018", "/products/homepod-mini", "https://cdn.dummyjson.com/product-images/mobile-accessories/apple-homepod-mini-cosmic-grey/1.webp", 4.6, 195, "هوم بود ميني — رمادي", "Apple HomePod Mini Cosmic Grey", "4849", "4849", "", "", "أو 810 ج.م/شهر على 6 شهور بدون فوائد", "or 810 EGP/month for 6 months, interest free", "", "", "إلكترونيات وصوتيات", "Electronics & audio", "", "", false, 18),
			new ProdSeed("electronics", "SKU-DK-019", "/products/amazon-echo-plus", "https://cdn.dummyjson.com/product-images/mobile-accessories/amazon-echo-plus/1.webp", 5.0, 21, "أمازون إيكو بلس — سماعة ذكية", "Amazon Echo Plus", "4849", "6479", "خصم 25٪", "-25%", "أو 810 ج.م/شهر على 6 شهور بدون فوائد", "or 810 EGP/month for 6 months, interest free", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "إلكترونيات وصوتيات", "Electronics & audio", "", "", false, 19),
			new ProdSeed("electronics", "SKU-DK-020", "/products/beats-flex", "https://cdn.dummyjson.com/product-images/mobile-accessories/beats-flex-wireless-earphones/1.webp", 4.2, 178, "بيتس فليكس — سماعة رقبة لاسلكية", "Beats Flex Wireless Earphones", "2399", "2399", "", "", "", "", "", "", "إلكترونيات وصوتيات", "Electronics & audio", "", "", false, 20),
			new ProdSeed("electronics", "SKU-DK-021", "/products/apple-watch-series-4", "https://cdn.dummyjson.com/product-images/mobile-accessories/apple-watch-series-4-gold/1.webp", 2.7, 117, "ساعة أبل سيريس 4 — ذهبي", "Apple Watch Series 4 Gold", "16949", "18839", "خصم 10٪", "-10%", "أو 2٬825 ج.م/شهر على 6 شهور بدون فوائد", "or 2825 EGP/month for 6 months, interest free", "", "", "إلكترونيات وصوتيات", "Electronics & audio", "", "", false, 21),
			new ProdSeed("electronics", "SKU-DK-022", "/products/airpower-wireless-charger", "https://cdn.dummyjson.com/product-images/mobile-accessories/apple-airpower-wireless-charger/1.webp", 3.7, 158, "شاحن لاسلكي AirPower", "Apple Airpower Wireless Charger", "3899", "3899", "", "", "أو 650 ج.م/شهر على 6 شهور بدون فوائد", "or 650 EGP/month for 6 months, interest free", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "إلكترونيات وصوتيات", "Electronics & audio", "", "", false, 22),
			new ProdSeed("electronics", "SKU-DK-023", "/products/magsafe-battery-pack", "https://cdn.dummyjson.com/product-images/mobile-accessories/apple-magsafe-battery-pack/1.webp", 3.6, 154, "بطارية ماج سيف — 1460 مللي أمبير", "Apple MagSafe Battery Pack", "4849", "4849", "", "", "أو 810 ج.م/شهر على 6 شهور بدون فوائد", "or 810 EGP/month for 6 months, interest free", "", "", "إلكترونيات وصوتيات", "Electronics & audio", "", "", false, 23),
			new ProdSeed("kitchen", "SKU-DK-024", "/products/microwave-oven-20l", "https://cdn.dummyjson.com/product-images/kitchen-accessories/microwave-oven/1.webp", 4.8, 13, "ميكروويف 20 لتر — 700 وات، أسود", "Microwave Oven", "4349", "5449", "خصم 20٪", "-20%", "أو 725 ج.م/شهر على 6 شهور بدون فوائد", "or 725 EGP/month for 6 months, interest free", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "اختيار دكان", "Dakkan pick", "", "", true, 24),
			new ProdSeed("kitchen", "SKU-DK-025", "/products/blender-15l", "https://cdn.dummyjson.com/product-images/kitchen-accessories/boxed-blender/1.webp", 4.6, 195, "خلاط كهربائي 1.5 لتر — 500 وات", "Boxed Blender", "1949", "2179", "خصم 10٪", "-10%", "", "", "", "", "مطبخ وأدوات طعام", "Kitchen & dining", "", "", true, 25),
			new ProdSeed("kitchen", "SKU-DK-026", "/products/hand-blender-400w", "https://cdn.dummyjson.com/product-images/kitchen-accessories/hand-blender/1.webp", 3.9, 166, "خلاط يدوي 400 وات مع ملحقات", "Hand Blender", "1699", "1699", "", "", "", "", "", "", "مطبخ وأدوات طعام", "Kitchen & dining", "", "", false, 26),
			new ProdSeed("kitchen", "SKU-DK-027", "/products/electric-stove-2-burner", "https://cdn.dummyjson.com/product-images/kitchen-accessories/electric-stove/1.webp", 4.1, 174, "بوتاجاز كهربائي محمول — لوحين", "Electric Stove", "2399", "3209", "خصم 25٪", "-25%", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "مطبخ وأدوات طعام", "Kitchen & dining", "", "", false, 27),
			new ProdSeed("kitchen", "SKU-DK-028", "/products/carbon-steel-wok-30", "https://cdn.dummyjson.com/product-images/kitchen-accessories/carbon-steel-wok/1.webp", 4.0, 170, "طاسة ووك ستانلس 30 سم", "Carbon Steel Wok", "1449", "1449", "", "", "", "", "", "", "مطبخ وأدوات طعام", "Kitchen & dining", "", "", false, 28),
			new ProdSeed("kitchen", "SKU-DK-029", "/products/steel-pot-glass-lid-5l", "https://cdn.dummyjson.com/product-images/kitchen-accessories/silver-pot-with-glass-cap/1.webp", 3.2, 137, "حلة ستانلس بغطاء زجاجي 5 لتر", "Silver Pot With Glass Cap", "1949", "2179", "خصم 10٪", "-10%", "", "", "", "", "مطبخ وأدوات طعام", "Kitchen & dining", "", "", false, 29),
			new ProdSeed("kitchen", "SKU-DK-030", "/products/chef-knife-8", "https://cdn.dummyjson.com/product-images/kitchen-accessories/knife/1.webp", 3.3, 141, "سكين شيف ألماني 8 بوصة", "Knife", "726", "726", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "مطبخ وأدوات طعام", "Kitchen & dining", "", "", false, 30),
			new ProdSeed("kitchen", "SKU-DK-031", "/products/spice-rack-wood-12", "https://cdn.dummyjson.com/product-images/kitchen-accessories/spice-rack/1.webp", 4.9, 17, "منظّم توابل خشبي — 12 برطمان", "Spice Rack", "969", "969", "", "", "", "", "", "", "وصل حديثاً", "New arrival", "", "", false, 31),
			new ProdSeed("kitchen", "SKU-DK-032", "/products/chopping-board-sesame", "https://cdn.dummyjson.com/product-images/kitchen-accessories/chopping-board/1.webp", 3.7, 158, "لوح تقطيع خشب السمسم", "Chopping Board", "629", "849", "خصم 25٪", "-25%", "", "", "", "", "مطبخ وأدوات طعام", "Kitchen & dining", "", "", false, 32),
			new ProdSeed("kitchen", "SKU-DK-033", "/products/nonstick-pan-26", "https://cdn.dummyjson.com/product-images/kitchen-accessories/pan/1.webp", 2.8, 121, "طاسة مانعة للالتصاق 26 سم", "Pan", "1199", "1339", "خصم 10٪", "-10%", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "مطبخ وأدوات طعام", "Kitchen & dining", "", "", false, 33),
			new ProdSeed("home-decor", "SKU-DK-034", "/products/sofa-3-seats-beige", "https://cdn.dummyjson.com/product-images/furniture/annibale-colombo-sofa/1.webp", 3.9, 166, "كنبة 3 مقاعد — قماش بيج", "Annibale Colombo Sofa", "121249", "151569", "خصم 20٪", "-20%", "أو 20٬210 ج.م/شهر على 6 شهور بدون فوائد", "or 20210 EGP/month for 6 months, interest free", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "اختيار دكان", "Dakkan pick", "", "", true, 34),
			new ProdSeed("home-decor", "SKU-DK-035", "/products/wooden-bed-king", "https://cdn.dummyjson.com/product-images/furniture/annibale-colombo-bed/1.webp", 4.8, 13, "سرير خشبي — مقاس كينج", "Annibale Colombo Bed", "92149", "102399", "خصم 10٪", "-10%", "أو 15٬360 ج.م/شهر على 6 شهور بدون فوائد", "or 15360 EGP/month for 6 months, interest free", "", "", "بيت وديكور", "Home & decor", "", "", true, 35),
			new ProdSeed("home-decor", "SKU-DK-036", "/products/bedside-table-cherry", "https://cdn.dummyjson.com/product-images/furniture/bedside-table-african-cherry/1.webp", 2.9, 125, "تسريحة سرير خشب كرز", "Bedside Table African Cherry", "14549", "14549", "", "", "أو 2٬425 ج.م/شهر على 6 شهور بدون فوائد", "or 2425 EGP/month for 6 months, interest free", "", "", "بيت وديكور", "Home & decor", "", "", false, 36),
			new ProdSeed("home-decor", "SKU-DK-037", "/products/office-chair-leather", "https://cdn.dummyjson.com/product-images/furniture/knoll-saarinen-executive-conference-chair/1.webp", 4.9, 17, "كرسي مكتبي جلد — أسود", "Knoll Saarinen Executive Conference Chair", "24249", "32339", "خصم 25٪", "-25%", "أو 4٬040 ج.م/شهر على 6 شهور بدون فوائد", "or 4040 EGP/month for 6 months, interest free", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "بيت وديكور", "Home & decor", "", "", false, 37),
			new ProdSeed("home-decor", "SKU-DK-038", "/products/bathroom-sink-mirror", "https://cdn.dummyjson.com/product-images/furniture/wooden-bathroom-sink-with-mirror/1.webp", 3.6, 154, "حوض حمام مع مرآة — أبيض", "Wooden Bathroom Sink With Mirror", "38799", "38799", "", "", "أو 6٬465 ج.م/شهر على 6 شهور بدون فوائد", "or 6465 EGP/month for 6 months, interest free", "", "", "بيت وديكور", "Home & decor", "", "", false, 38),
			new ProdSeed("home-decor", "SKU-DK-039", "/products/table-lamp-brass", "https://cdn.dummyjson.com/product-images/home-decoration/table-lamp/1.webp", 3.5, 150, "أباجورة طاولة نحاسية", "Table Lamp", "2399", "2679", "خصم 10٪", "-10%", "", "", "", "", "وصل حديثاً", "New arrival", "", "", false, 39),
			new ProdSeed("home-decor", "SKU-DK-040", "/products/decorative-plant-90", "https://cdn.dummyjson.com/product-images/home-decoration/house-showpiece-plant/1.webp", 4.7, 9, "نبات زينة صناعي — 90 سم", "House Showpiece Plant", "1949", "1949", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "بيت وديكور", "Home & decor", "", "", false, 40),
			new ProdSeed("home-decor", "SKU-DK-041", "/products/ceramic-plant-pot-25", "https://cdn.dummyjson.com/product-images/home-decoration/plant-pot/1.webp", 3.0, 129, "أصيص سيراميك — 25 سم", "Plant Pot", "726", "726", "", "", "", "", "", "", "بيت وديكور", "Home & decor", "", "", false, 41),
			new ProdSeed("home-decor", "SKU-DK-042", "/products/wooden-swing-chair", "https://cdn.dummyjson.com/product-images/home-decoration/decoration-swing/1.webp", 3.2, 137, "كرسي هزاز خشبي", "Decoration Swing", "2899", "3879", "خصم 25٪", "-25%", "", "", "", "", "بيت وديكور", "Home & decor", "", "", false, 42),
			new ProdSeed("home-decor", "SKU-DK-043", "/products/family-photo-frame-12", "https://cdn.dummyjson.com/product-images/home-decoration/family-tree-photo-frame/1.webp", 4.5, 190, "برواز شجرة العائلة — 12 صورة", "Family Tree Photo Frame", "1449", "1619", "خصم 10٪", "-10%", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "بيت وديكور", "Home & decor", "", "", false, 43),
			new ProdSeed("health-beauty", "SKU-DK-044", "/products/ck-one-200ml", "https://cdn.dummyjson.com/product-images/fragrances/calvin-klein-ck-one/1.webp", 4.4, 186, "عطر CK One — 200 مل", "Calvin Klein CK One", "2399", "2399", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "صحة وجمال", "Health & beauty", "", "", true, 44),
			new ProdSeed("health-beauty", "SKU-DK-045", "/products/coco-noir-100ml", "https://cdn.dummyjson.com/product-images/fragrances/chanel-coco-noir-eau-de/1.webp", 4.3, 182, "عطر كوكو نوار شانيل — 100 مل", "Chanel Coco Noir Eau De", "6299", "7879", "خصم 20٪", "-20%", "أو 1٬050 ج.م/شهر على 6 شهور بدون فوائد", "or 1050 EGP/month for 6 months, interest free", "", "", "اختيار دكان", "Dakkan pick", "", "", true, 45),
			new ProdSeed("health-beauty", "SKU-DK-046", "/products/dior-jadore-100ml", "https://cdn.dummyjson.com/product-images/fragrances/dior-j%27adore/1.webp", 3.8, 162, "عطر ديور جادور — 100 مل", "Dior J'adore", "4349", "4349", "", "", "أو 725 ج.م/شهر على 6 شهور بدون فوائد", "or 725 EGP/month for 6 months, interest free", "", "", "صحة وجمال", "Health & beauty", "", "", false, 46),
			new ProdSeed("health-beauty", "SKU-DK-047", "/products/gucci-bloom-100ml", "https://cdn.dummyjson.com/product-images/fragrances/gucci-bloom-eau-de/1.webp", 2.7, 117, "عطر جوتشي بلوم — 100 مل", "Gucci Bloom Eau de", "3899", "5209", "خصم 25٪", "-25%", "أو 650 ج.م/شهر على 6 شهور بدون فوائد", "or 650 EGP/month for 6 months, interest free", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "صحة وجمال", "Health & beauty", "", "", false, 47),
			new ProdSeed("health-beauty", "SKU-DK-048", "/products/essence-mascara", "https://cdn.dummyjson.com/product-images/beauty/essence-mascara-lash-princess/1.webp", 2.6, 113, "ماسكارا إيسنس — أسود", "Essence Mascara Lash Princess", "484", "484", "", "", "", "", "", "", "صحة وجمال", "Health & beauty", "", "", false, 48),
			new ProdSeed("health-beauty", "SKU-DK-049", "/products/eyeshadow-palette-12", "https://cdn.dummyjson.com/product-images/beauty/eyeshadow-palette-with-mirror/1.webp", 2.9, 125, "باليت ظلال عيون مع مرآة — 12 لون", "Eyeshadow Palette with Mirror", "969", "1089", "خصم 10٪", "-10%", "", "", "", "", "وصل حديثاً", "New arrival", "", "", false, 49),
			new ProdSeed("health-beauty", "SKU-DK-050", "/products/red-lipstick-matte", "https://cdn.dummyjson.com/product-images/beauty/red-lipstick/1.webp", 4.4, 186, "أحمر شفاه مطفي — أحمر", "Red Lipstick", "629", "629", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "صحة وجمال", "Health & beauty", "", "", false, 50),
			new ProdSeed("health-beauty", "SKU-DK-051", "/products/olay-body-wash-700", "https://cdn.dummyjson.com/product-images/skin-care/olay-ultra-moisture-shea-butter-body-wash/1.webp", 4.5, 190, "غسول جسم أولاي — 700 مل", "Olay Ultra Moisture Shea Butter Body Wash", "629", "629", "", "", "", "", "", "", "صحة وجمال", "Health & beauty", "", "", false, 51),
			new ProdSeed("health-beauty", "SKU-DK-052", "/products/vaseline-lotion-400", "https://cdn.dummyjson.com/product-images/skin-care/vaseline-men-body-and-face-lotion/1.webp", 3.2, 137, "لوشن فازلين للرجال — 400 مل", "Vaseline Men Body and Face Lotion", "484", "659", "خصم 25٪", "-25%", "", "", "", "", "صحة وجمال", "Health & beauty", "", "", false, 52),
			new ProdSeed("health-beauty", "SKU-DK-053", "/products/hand-soap-500", "https://cdn.dummyjson.com/product-images/skin-care/attitude-super-leaves-hand-soap/1.webp", 3.2, 137, "صابون يدين أتيتيود — 500 مل", "Attitude Super Leaves Hand Soap", "435", "489", "خصم 10٪", "-10%", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "صحة وجمال", "Health & beauty", "", "", false, 53),
			new ProdSeed("accessories", "SKU-DK-054", "/products/rolex-datejust", "https://cdn.dummyjson.com/product-images/mens-watches/rolex-datejust/1.webp", 3.7, 158, "ساعة رولكس ديتجست — ستانلس ستيل", "Rolex Datejust", "533499", "533499", "", "", "أو 88٬915 ج.م/شهر على 6 شهور بدون فوائد", "or 88915 EGP/month for 6 months, interest free", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "ساعات وإكسسوارات", "Watches & accessories", "", "", true, 54),
			new ProdSeed("accessories", "SKU-DK-055", "/products/longines-master", "https://cdn.dummyjson.com/product-images/mens-watches/longines-master-collection/1.webp", 3.9, 166, "لونجين ماستر كوليكشن — سوار جلد", "Longines Master Collection", "72749", "80839", "خصم 10٪", "-10%", "أو 12٬125 ج.م/شهر على 6 شهور بدون فوائد", "or 12125 EGP/month for 6 months, interest free", "", "", "ساعات وإكسسوارات", "Watches & accessories", "", "", true, 55),
			new ProdSeed("accessories", "SKU-DK-056", "/products/rolex-submariner", "https://cdn.dummyjson.com/product-images/mens-watches/rolex-submariner-watch/1.webp", 2.7, 117, "ساعة رولكس سابمارينر — أسود", "Rolex Submariner Watch", "678999", "798829", "خصم 15٪", "-15%", "أو 113٬165 ج.م/شهر على 6 شهور بدون فوائد", "or 113165 EGP/month for 6 months, interest free", "", "", "الأكثر مبيعاً", "Best seller", "", "", false, 56),
			new ProdSeed("accessories", "SKU-DK-057", "/products/womens-wrist-watch", "https://cdn.dummyjson.com/product-images/womens-watches/women%27s-wrist-watch/1.webp", 3.5, 150, "ساعة يد نسائية — سوار معدن", "Women's Wrist Watch", "6299", "8409", "خصم 25٪", "-25%", "أو 1٬050 ج.م/شهر على 6 شهور بدون فوائد", "or 1050 EGP/month for 6 months, interest free", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "ساعات وإكسسوارات", "Watches & accessories", "", "", false, 57),
			new ProdSeed("accessories", "SKU-DK-058", "/products/gold-watch-women", "https://cdn.dummyjson.com/product-images/womens-watches/watch-gold-for-women/1.webp", 4.2, 178, "ساعة نسائية ذهبية", "Watch Gold for Women", "38799", "38799", "", "", "أو 6٬465 ج.م/شهر على 6 شهور بدون فوائد", "or 6465 EGP/month for 6 months, interest free", "", "", "ساعات وإكسسوارات", "Watches & accessories", "", "", false, 58),
			new ProdSeed("accessories", "SKU-DK-059", "/products/black-sunglasses", "https://cdn.dummyjson.com/product-images/sunglasses/black-sun-glasses/1.webp", 4.4, 186, "نظارة شمس سوداء كلاسيك", "Black Sun Glasses", "1449", "1619", "خصم 10٪", "-10%", "", "", "", "", "ساعات وإكسسوارات", "Watches & accessories", "", "", false, 59),
			new ProdSeed("accessories", "SKU-DK-060", "/products/classic-sunglasses-brown", "https://cdn.dummyjson.com/product-images/sunglasses/classic-sun-glasses/1.webp", 3.9, 166, "نظارة شمس كلاسيكية — بني", "Classic Sun Glasses", "1199", "1199", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "ساعات وإكسسوارات", "Watches & accessories", "", "", false, 60),
			new ProdSeed("accessories", "SKU-DK-061", "/products/blue-handbag", "https://cdn.dummyjson.com/product-images/womens-bags/blue-women%27s-handbag/1.webp", 2.9, 125, "شنطة يد نسائية — أزرق", "Blue Women's Handbag", "2399", "2399", "", "", "", "", "", "", "ساعات وإكسسوارات", "Watches & accessories", "", "", false, 61),
			new ProdSeed("accessories", "SKU-DK-062", "/products/prada-handbag", "https://cdn.dummyjson.com/product-images/womens-bags/prada-women-bag/1.webp", 2.7, 117, "شنطة برادا جلد — أسود", "Prada Women Bag", "29099", "38809", "خصم 25٪", "-25%", "أو 4٬850 ج.م/شهر على 6 شهور بدون فوائد", "or 4850 EGP/month for 6 months, interest free", "", "", "ساعات وإكسسوارات", "Watches & accessories", "", "", false, 62),
			new ProdSeed("accessories", "SKU-DK-063", "/products/green-crystal-earring", "https://cdn.dummyjson.com/product-images/womens-jewellery/green-crystal-earring/1.webp", 4.0, 170, "حلق كريستال أخضر", "Green Crystal Earring", "1449", "1619", "خصم 10٪", "-10%", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "ساعات وإكسسوارات", "Watches & accessories", "", "", false, 63),
			new ProdSeed("sports", "SKU-DK-064", "/products/tennis-racket-pro", "https://cdn.dummyjson.com/product-images/sports-accessories/tennis-racket/1.webp", 4.0, 170, "مضرب تنس احترافي", "Tennis Racket", "2399", "2399", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "رياضة وخارج البيت", "Sports & outdoors", "", "", true, 64),
			new ProdSeed("sports", "SKU-DK-065", "/products/basketball-size-7", "https://cdn.dummyjson.com/product-images/sports-accessories/basketball/1.webp", 4.7, 9, "كرة سلة مقاس 7", "Basketball", "726", "819", "خصم 10٪", "-10%", "", "", "", "", "رياضة وخارج البيت", "Sports & outdoors", "", "", true, 65),
			new ProdSeed("sports", "SKU-DK-066", "/products/football-size-5", "https://cdn.dummyjson.com/product-images/sports-accessories/football/1.webp", 3.3, 141, "كرة قدم مقاس 5", "Football", "872", "872", "", "", "", "", "", "", "رياضة وخارج البيت", "Sports & outdoors", "", "", false, 66),
			new ProdSeed("sports", "SKU-DK-067", "/products/volleyball-official", "https://cdn.dummyjson.com/product-images/sports-accessories/volleyball/1.webp", 3.8, 162, "كرة طائرة قانونية", "Volleyball", "581", "779", "خصم 25٪", "-25%", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "رياضة وخارج البيت", "Sports & outdoors", "", "", false, 67),
			new ProdSeed("sports", "SKU-DK-068", "/products/baseball-glove", "https://cdn.dummyjson.com/product-images/sports-accessories/baseball-glove/1.webp", 4.0, 170, "جوانتيك كرة بيسبول", "Baseball Glove", "1199", "1199", "", "", "", "", "", "", "رياضة وخارج البيت", "Sports & outdoors", "", "", false, 68),
			new ProdSeed("sports", "SKU-DK-069", "/products/golf-iron-7", "https://cdn.dummyjson.com/product-images/sports-accessories/iron-golf/1.webp", 4.4, 186, "مضرب جولف حديد 7", "Iron Golf", "2399", "2679", "خصم 10٪", "-10%", "", "", "", "", "رياضة وخارج البيت", "Sports & outdoors", "", "", false, 69),
			new ProdSeed("sports", "SKU-DK-070", "/products/shuttlecock-12", "https://cdn.dummyjson.com/product-images/sports-accessories/feather-shuttlecock/1.webp", 2.9, 125, "ريشة بادمنتون — 12 قطعة", "Feather Shuttlecock", "290", "290", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "رياضة وخارج البيت", "Sports & outdoors", "", "", false, 70),
			new ProdSeed("sports", "SKU-DK-071", "/products/tennis-balls-3", "https://cdn.dummyjson.com/product-images/sports-accessories/tennis-ball/1.webp", 4.1, 174, "كرات تنس — 3 كرات", "Tennis Ball", "338", "338", "", "", "", "", "", "", "رياضة وخارج البيت", "Sports & outdoors", "", "", false, 71),
			new ProdSeed("offers", "SKU-DK-072", "/products/iphone-6-32", "https://cdn.dummyjson.com/product-images/smartphones/iphone-6/1.webp", 3.4, 145, "آيفون 6 — 32 جيجا", "iPhone 6", "14549", "20789", "خصم 30٪", "-30%", "أو 2٬425 ج.م/شهر على 6 شهور بدون فوائد", "or 2425 EGP/month for 6 months, interest free", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "عروض الأسبوع", "Weekly offers", "عرض اليوم", "Deal of the day", true, 72),
			new ProdSeed("offers", "SKU-DK-073", "/products/oppo-k1", "https://cdn.dummyjson.com/product-images/smartphones/oppo-k1/1.webp", 4.2, 178, "أوبو K1 — 64 جيجا", "Oppo K1", "14549", "19409", "خصم 25٪", "-25%", "أو 2٬425 ج.م/شهر على 6 شهور بدون فوائد", "or 2425 EGP/month for 6 months, interest free", "", "", "عروض الأسبوع", "Weekly offers", "", "", true, 73),
			new ProdSeed("offers", "SKU-DK-074", "/products/realme-x", "https://cdn.dummyjson.com/product-images/smartphones/realme-x/1.webp", 3.7, 158, "ريلمي X — 64 جيجا", "Realme X", "14549", "22389", "خصم 35٪", "-35%", "أو 2٬425 ج.م/شهر على 6 شهور بدون فوائد", "or 2425 EGP/month for 6 months, interest free", "", "", "عروض الأسبوع", "Weekly offers", "عرض اليوم", "Deal of the day", false, 74),
			new ProdSeed("offers", "SKU-DK-075", "/products/realme-xt", "https://cdn.dummyjson.com/product-images/smartphones/realme-xt/1.webp", 4.6, 195, "ريلمي XT — 128 جيجا", "Realme XT", "16949", "21199", "خصم 20٪", "-20%", "أو 2٬825 ج.م/شهر على 6 شهور بدون فوائد", "or 2825 EGP/month for 6 months, interest free", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "عروض الأسبوع", "Weekly offers", "", "", false, 75),
			new ProdSeed("offers", "SKU-DK-076", "/products/galaxy-s8", "https://cdn.dummyjson.com/product-images/smartphones/samsung-galaxy-s8/1.webp", 4.4, 186, "سامسونج جالاكسي S8 — 64 جيجا", "Samsung Galaxy S8", "24249", "34649", "خصم 30٪", "-30%", "أو 4٬040 ج.م/شهر على 6 شهور بدون فوائد", "or 4040 EGP/month for 6 months, interest free", "", "", "عروض الأسبوع", "Weekly offers", "عرض اليوم", "Deal of the day", false, 76),
			new ProdSeed("offers", "SKU-DK-077", "/products/vivo-v9", "https://cdn.dummyjson.com/product-images/smartphones/vivo-v9/1.webp", 3.6, 154, "فيفو V9 — 64 جيجا", "Vivo V9", "14549", "19409", "خصم 25٪", "-25%", "أو 2٬425 ج.م/شهر على 6 شهور بدون فوائد", "or 2425 EGP/month for 6 months, interest free", "", "", "عروض الأسبوع", "Weekly offers", "", "", false, 77),
			new ProdSeed("offers", "SKU-DK-078", "/products/vivo-x21", "https://cdn.dummyjson.com/product-images/smartphones/vivo-x21/1.webp", 4.3, 182, "فيفو X21 — 128 جيجا", "Vivo X21", "24249", "37319", "خصم 35٪", "-35%", "أو 4٬040 ج.م/شهر على 6 شهور بدون فوائد", "or 4040 EGP/month for 6 months, interest free", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "عروض الأسبوع", "Weekly offers", "عرض اليوم", "Deal of the day", false, 78),
			new ProdSeed("offers", "SKU-DK-079", "/products/party-glasses", "https://cdn.dummyjson.com/product-images/sunglasses/party-glasses/1.webp", 2.8, 121, "نظارة شمس للسهرات", "Party Glasses", "969", "1219", "خصم 20٪", "-20%", "", "", "", "", "عروض الأسبوع", "Weekly offers", "", "", false, 79),
			new ProdSeed("offers", "SKU-DK-080", "/products/sunglasses-polarized", "https://cdn.dummyjson.com/product-images/sunglasses/sunglasses/1.webp", 3.0, 129, "نظارة شمس بولارايزد", "Sunglasses", "1099", "1479", "خصم 25٪", "-25%", "", "", "", "", "عروض الأسبوع", "Weekly offers", "", "", false, 80),
			new ProdSeed("offers", "SKU-DK-081", "/products/heshe-leather-bag", "https://cdn.dummyjson.com/product-images/womens-bags/heshe-women%27s-leather-bag/1.webp", 4.9, 17, "شنطة هاشيه جلد — بني", "Heshe Women's Leather Bag", "6299", "9009", "خصم 30٪", "-30%", "أو 1٬050 ج.م/شهر على 6 شهور بدون فوائد", "or 1050 EGP/month for 6 months, interest free", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "عروض الأسبوع", "Weekly offers", "عرض اليوم", "Deal of the day", false, 81),
			new ProdSeed("kitchen", "SKU-DK-201", "/products/pink-granite-cookware-set-634", "/products/dk-634.webp", 4.6, 17, "طقم حلل جرانيت نيو فلام هاي كوبي لون وردي", "Pink Granite Cookware Set", "5060", "5060", "", "", "أو 843 ج.م/شهر على 6 شهور بدون فوائد", "or 843 EGP/month for 6 months, interest free", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 201),
			new ProdSeed("kitchen", "SKU-DK-202", "/products/siflun-turkish-titanium-grill-pan-size-28-824", "/products/dk-824.webp", 3.3, 6, "جريل سافلون تيتانيوم تركي مقاس 28", "Siflun Turkish Titanium Grill Pan Size 28", "1438", "1438", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 202),
			new ProdSeed("kitchen", "SKU-DK-203", "/products/cast-aluminum-cookware-set-11-piece-641", "/products/dk-641.webp", 4.5, 26, "طقم حلل جيرانيت نيوفلام هاي كوبي خامات ايطالي 11 قطعه", "Cast Aluminum Cookware Set 11 Piece", "4945", "4945", "", "", "أو 824 ج.م/شهر على 6 شهور بدون فوائد", "or 824 EGP/month for 6 months, interest free", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 203),
			new ProdSeed("kitchen", "SKU-DK-204", "/products/grill-double-turkish-size-36-711", "/products/dk-711.webp", 4.5, 11, "جريل دبل تركى مقاس 36", "Grill Double Turkish Size 36", "1237", "1237", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 204),
			new ProdSeed("kitchen", "SKU-DK-205", "/products/siflun-turkish-titanium-frying-pan-size-26-823", "/products/dk-823.webp", 4.5, 6, "مقلاية سافلون تيتانيوم تركي مقاس 26", "Siflun Turkish Titanium Frying Pan Size 26", "1093", "1093", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 205),
			new ProdSeed("kitchen", "SKU-DK-206", "/products/turkish-crepe-pan-size-26-821", "/products/dk-821.webp", 4, 6, "كريب تركي مقاس 26", "Turkish Crepe Pan Size 26", "443", "443", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 206),
			new ProdSeed("kitchen", "SKU-DK-207", "/products/turkish-granite-cookware-set-nitlon-826", "/products/dk-826.webp", 4.7, 6, "طقم رخامي تركي نيتلون", "Turkish Granite Cookware Set Nitlon", "4888", "4888", "", "", "أو 815 ج.م/شهر على 6 شهور بدون فوائد", "or 815 EGP/month for 6 months, interest free", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 207),
			new ProdSeed("kitchen", "SKU-DK-208", "/products/24-piece-granite-cookware-set-647", "/products/dk-647.webp", 4.7, 22, "طقم حلل جرانيت 24 قطعة", "24-Piece Granite Cookware Set", "11500", "11500", "", "", "أو 1917 ج.م/شهر على 6 شهور بدون فوائد", "or 1917 EGP/month for 6 months, interest free", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 208),
			new ProdSeed("kitchen", "SKU-DK-209", "/products/18-piece-cookware-set-828", "/products/dk-828.webp", 4.3, 6, "طقم حلل 18 قطعة", "18-Piece Cookware Set", "13800", "13800", "", "", "أو 2300 ج.م/شهر على 6 شهور بدون فوائد", "or 2300 EGP/month for 6 months, interest free", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 209),
			new ProdSeed("kitchen", "SKU-DK-210", "/products/siflun-turkish-titanium-pot-size-20-831", "/products/dk-831.webp", 4.8, 6, "حلة سافلون تيتانيوم تركي مقاس 20", "Siflun Turkish Titanium Pot Size 20", "1208", "1208", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 210),
			new ProdSeed("kitchen", "SKU-DK-211", "/products/stainless-steel-utensil-set-374", "/products/dk-374.webp", 4.4, 30, "طقم أدوات طبخ استانلس بحامل", "Stainless Steel Utensil Set", "1494", "1494", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", true, 211),
			new ProdSeed("kitchen", "SKU-DK-212", "/products/stainless-steel-kitchen-utensil-set-criss-cross-356", "/products/dk-356.webp", 4.3, 60, "طقم أدوات طبخ ستانلس بنقشة كاروهات", "Stainless Steel Kitchen Utensil Set, Criss-Cross", "1379", "1379", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 212),
			new ProdSeed("kitchen", "SKU-DK-213", "/products/stainless-steel-kitchen-utensil-set-twisted-grip-378", "/products/dk-378.webp", 4.1, 34, "طقم أدوات مطبخ ستانلس بإيد مبرومة", "Stainless Steel Kitchen Utensil Set, Twisted Grip", "2069", "2069", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 213),
			new ProdSeed("kitchen", "SKU-DK-214", "/products/silicone-kitchen-utensil-set-617", "/products/dk-617.webp", 4.5, 83, "طقم أدوات طبخ سيليكون مع حامل", "Silicone Kitchen Utensil Set", "689", "689", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 214),
			new ProdSeed("kitchen", "SKU-DK-215", "/products/kitchen-openers-gadgets-set-on-stand-4-designs-761", "/products/dk-761.webp", 4.2, 6, "طقم فتاحات وأدوات مطبخ على حامل - 4 أشكال", "Kitchen Openers & Gadgets Set on Stand - 4 Designs", "460", "460", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 215),
			new ProdSeed("kitchen", "SKU-DK-216", "/products/ice-box-with-scoop-1001", "/products/dk-1001.webp", 4.5, 6, "حافظة تلج بمغرفة", "Ice Box with Scoop", "368", "368", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 216),
			new ProdSeed("kitchen", "SKU-DK-217", "/products/stainless-steel-serving-set-7-pieces-steel-handles-742", "/products/dk-742.webp", 4.2, 6, "طقم توزيع استيل 7 قطع يد استيل", "Stainless Steel Serving Set, 7 Pieces, Steel Handles", "1007", "1007", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 217),
			new ProdSeed("kitchen", "SKU-DK-218", "/products/kitchen-gadgets-set-on-stand-code-011-762", "/products/dk-762.webp", 5, 6, "طقم فتاحات وأدوات مطبخ على حامل كود 011", "Kitchen Gadgets Set on Stand Code 011", "633", "633", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 218),
			new ProdSeed("kitchen", "SKU-DK-219", "/products/wide-stainless-steel-serving-set-7-pieces-744", "/products/dk-744.webp", 3.5, 6, "طقم توزيع استيل 7 قطع عريض", "Wide Stainless Steel Serving Set, 7 Pieces", "1697", "1697", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 219),
			new ProdSeed("kitchen", "SKU-DK-220", "/products/single-tier-dish-drying-rack-990", "/products/dk-990.webp", 4.2, 6, "صفاية أطباق دور واحد", "Single-Tier Dish Drying Rack", "851", "851", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 220),
			new ProdSeed("kitchen", "SKU-DK-221", "/products/8-piece-knife-set-with-acrylic-stand-480", "/products/dk-480.webp", 4.5, 28, "طقم سكاكين ٨ قطع مع حامل شفاف", "8-Piece Knife Set with Acrylic Stand", "1265", "1265", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 221),
			new ProdSeed("kitchen", "SKU-DK-222", "/products/cutlery-set-with-stand-30-pieces-736", "/products/dk-736.webp", 4.7, 6, "طقم توزيع معالق 30 قطعة", "Cutlery Set with Stand, 30 Pieces", "1743", "1743", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", true, 222),
			new ProdSeed("kitchen", "SKU-DK-223", "/products/knife-set-with-block-code-03-7-pieces-759", "/products/dk-759.webp", 4, 6, "طقم سكاكين على حامل كود 03 - 7 قطع", "Knife Set with Block Code 03 - 7 Pieces", "1122", "1122", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 223),
			new ProdSeed("kitchen", "SKU-DK-224", "/products/knife-set-with-wooden-block-riveted-black-handles-397", "/products/dk-397.webp", 4.5, 20, "طقم سكاكين مع ستاند خشب", "Knife Set with Wooden Block, Riveted Black Handles", "1087", "1087", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 224),
			new ProdSeed("kitchen", "SKU-DK-225", "/products/plain-serving-cutlery-set-24-pieces-741", "/products/dk-741.webp", 4.3, 6, "طقم توزيع معالق سادة 24 قطعة", "Plain Serving Cutlery Set, 24 Pieces", "1122", "1122", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 225),
			new ProdSeed("kitchen", "SKU-DK-226", "/products/colored-cutlery-set-with-stand-24-pieces-740", "/products/dk-740.webp", 4.7, 6, "طقم توزيع معالق ألوان 24 قطعة", "Colored Cutlery Set with Stand, 24 Pieces", "1570", "1570", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 226),
			new ProdSeed("kitchen", "SKU-DK-227", "/products/knife-set-on-wooden-block-with-wooden-cutting-board-994", "/products/dk-994.webp", 4.7, 6, "طقم سكاكين على حامل خشب + لوح تقطيع خشب", "Knife Set on Wooden Block with Wooden Cutting Board", "1265", "1265", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 227),
			new ProdSeed("kitchen", "SKU-DK-228", "/products/cutlery-set-30-pieces-4mm-with-steel-stand-981", "/products/dk-981.webp", 4.2, 10, "طقم معالق 30 قطعة 4 ملي بحامل استيل", "Cutlery Set 30 Pieces 4mm with Steel Stand", "1553", "1553", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 228),
			new ProdSeed("kitchen", "SKU-DK-229", "/products/tefal-knife-set-on-rotating-stand-9-pieces-757", "/products/dk-757.webp", 4.5, 6, "طقم سكاكين تيفال على حامل دوار 9 قطع", "Tefal Knife Set on Rotating Stand - 9 Pieces", "897", "897", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 229),
			new ProdSeed("kitchen", "SKU-DK-230", "/products/cutlery-set-30-pieces-5mm-with-steel-stand-980", "/products/dk-980.webp", 4.3, 10, "طقم معالق 30 قطعة 5 ملي بحامل استيل", "Cutlery Set 30 Pieces 5mm with Steel Stand", "1668", "1668", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 230),
			new ProdSeed("kitchen", "SKU-DK-231", "/products/wood-print-melamine-dinner-set-654", "/products/dk-654.webp", 4.6, 20, "طقم ميلامين 40 قطعة خشبي", "Wood Print Melamine Dinner Set", "1840", "1840", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 231),
			new ProdSeed("kitchen", "SKU-DK-232", "/products/melamine-dinnerware-set-pink-lotus-292", "/products/dk-292.webp", 4.3, 16, "طقم أطباق ميلامين بورد وردي 38 قطعة", "Melamine Dinnerware Set, Pink Lotus", "1898", "1898", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 232),
			new ProdSeed("kitchen", "SKU-DK-233", "/products/marble-pattern-dinnerware-set-pink-cream-657", "/products/dk-657.webp", 4.6, 25, "طقم ميلامين 40 قطعة رخامي بمبي وكريمي", "Marble Pattern Dinnerware Set, Pink & Cream", "1840", "1840", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", true, 233),
			new ProdSeed("kitchen", "SKU-DK-234", "/products/yellow-melamine-bowls-and-plates-252", "/products/dk-252.webp", 4.1, 14, "أطباق ميلامين صفرا", "Yellow Melamine Bowls and Plates", "189", "189", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 234),
			new ProdSeed("kitchen", "SKU-DK-235", "/products/floral-dinnerware-set-707", "/products/dk-707.webp", 4.7, 7, "طقم سفرة بنقشة ورق", "Floral Dinnerware Set", "2024", "2024", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 235),
			new ProdSeed("kitchen", "SKU-DK-236", "/products/48-piece-ceramic-dinner-set-727", "/products/dk-727.webp", 4.6, 53, "طقم عشا 48 قطعة", "48-Piece Ceramic Dinner Set", "6325", "6325", "", "", "أو 1054 ج.م/شهر على 6 شهور بدون فوائد", "or 1054 EGP/month for 6 months, interest free", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 236),
			new ProdSeed("kitchen", "SKU-DK-237", "/products/wood-print-dinner-set-731", "/products/dk-731.webp", 4.5, 6, "طقم عشاء 28 قطعة بنقش الخشب", "Wood Print Dinner Set", "5348", "5348", "", "", "أو 891 ج.م/شهر على 6 شهور بدون فوائد", "or 891 EGP/month for 6 months, interest free", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 237),
			new ProdSeed("kitchen", "SKU-DK-238", "/products/fluted-floral-tart-dish-714", "/products/dk-714.webp", 4.8, 19, "صنيه تقديم عشاء كبير", "Fluted Floral Tart Dish", "368", "368", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 238),
			new ProdSeed("kitchen", "SKU-DK-239", "/products/graded-dinner-set-27-pieces-977", "/products/dk-977.webp", 4.2, 10, "طقم عشاء مدرج 27 قطعة", "Graded Dinner Set 27 Pieces", "6210", "6210", "", "", "أو 1035 ج.م/شهر على 6 شهور بدون فوائد", "or 1035 EGP/month for 6 months, interest free", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 239),
			new ProdSeed("kitchen", "SKU-DK-240", "/products/dinner-set-32-pieces-black-and-white-tree-design-723", "/products/dk-723.webp", 4.8, 36, "طقم عشا 32 ق", "Dinner Set, 32 Pieces, Black and White Tree Design", "5750", "5750", "", "", "أو 958 ج.م/شهر على 6 شهور بدون فوائد", "or 958 EGP/month for 6 months, interest free", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 240),
			new ProdSeed("kitchen", "SKU-DK-241", "/products/ceramic-tulip-mug-with-gingham-pattern-206", "/products/dk-206.webp", 4.6, 11, "مج سيراميك ورد توليب بنقشة كاروهات", "Ceramic Tulip Mug with Gingham Pattern", "251", "251", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 241),
			new ProdSeed("kitchen", "SKU-DK-242", "/products/porcelain-coffee-cup-set-479", "/products/dk-479.webp", 4.8, 6, "طقم فناجين قهوة بورسلين بالصحون", "Porcelain coffee cup set", "1494", "1494", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 242),
			new ProdSeed("kitchen", "SKU-DK-243", "/products/cherry-print-ceramic-mug-white-with-flowers-549", "/products/dk-549.webp", 4.5, 72, "كوباية سيراميك بيضا بنقشة كرز وورد", "Cherry Print Ceramic Mug, White with Flowers", "351", "351", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 243),
			new ProdSeed("kitchen", "SKU-DK-244", "/products/ceramic-mug-with-lilac-butterfly-409", "/products/dk-409.webp", 4.3, 50, "كوباية سيراميك بفراشة موف", "Ceramic Mug with Lilac Butterfly", "294", "294", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", true, 244),
			new ProdSeed("kitchen", "SKU-DK-245", "/products/clear-glass-champagne-flute-with-bow-598", "/products/dk-598.webp", 4.5, 4, "كاسة شامبانيا زجاج بفيونكة", "Clear Glass Champagne Flute with Bow", "229", "229", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 245),
			new ProdSeed("kitchen", "SKU-DK-246", "/products/bubble-textured-coffee-cup-set-with-gold-stand-470", "/products/dk-470.webp", 4.7, 26, "طقم فناجين قهوة بوبل بحامل دهب", "Bubble Textured Coffee Cup Set with Gold Stand", "1724", "1724", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 246),
			new ProdSeed("kitchen", "SKU-DK-247", "/products/clear-glass-mug-with-bow-608", "/products/dk-608.webp", 4.4, 5, "كوباية زجاج شفاف بفيونكة", "Clear Glass Mug with Bow", "172", "172", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 247),
			new ProdSeed("kitchen", "SKU-DK-248", "/products/ceramic-mug-with-pink-bow-white-glaze-622", "/products/dk-622.webp", 4.7, 20, "كوباية سيراميك بيضا بفيونكة وردي", "Ceramic Mug with Pink Bow, White Glaze", "229", "229", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 248),
			new ProdSeed("kitchen", "SKU-DK-249", "/products/glazed-ceramic-ring-mug-614", "/products/dk-614.webp", 4.5, 20, "كوباية سيراميك ملونة بالدوائر", "Glazed Ceramic Ring Mug", "344", "344", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 249),
			new ProdSeed("kitchen", "SKU-DK-250", "/products/gold-trim-coffee-cup-set-621", "/products/dk-621.webp", 4.3, 39, "طقم فناجين قهوة بصحون", "Gold Trim Coffee Cup Set", "1379", "1379", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 250),
			new ProdSeed("kitchen", "SKU-DK-251", "/products/hexagonal-glass-snack-divider-with-deer-handle-ribbed-224", "/products/dk-224.webp", 4.4, 11, "مقسمة تسالي زجاج مسدسة بيد غزالة مضلع", "Hexagonal Glass Snack Divider with Deer Handle, Ribbed", "863", "863", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 251),
			new ProdSeed("kitchen", "SKU-DK-252", "/products/glass-fruit-bowl-with-gold-pedestal-smoked-grey-460", "/products/dk-460.webp", 4.4, 50, "بولة فاكهة زجاج رمادي دخاني بقاعدة ذهبي", "Glass Fruit Bowl with Gold Pedestal, Smoked Grey", "804", "804", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 252),
			new ProdSeed("kitchen", "SKU-DK-253", "/products/square-serving-tray-713", "/products/dk-713.webp", 4.4, 22, "صينية تقديم مربعة", "Square Serving Tray", "230", "230", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 253),
			new ProdSeed("kitchen", "SKU-DK-254", "/products/nested-serving-trays-set-pink-line-art-284", "/products/dk-284.webp", 4.6, 15, "طقم 3 صواني تقديم متداخلة بمبي", "Nested Serving Trays Set, Pink Line Art", "317", "317", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 254),
			new ProdSeed("kitchen", "SKU-DK-255", "/products/glass-fruit-bowl-with-gold-stand-431", "/products/dk-431.webp", 5, 4, "طبق فاكهة زجاج بقاعدة ذهبي", "Glass Fruit Bowl with Gold Stand", "420", "420", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", true, 255),
			new ProdSeed("kitchen", "SKU-DK-256", "/products/nesting-serving-tray-set-283", "/products/dk-283.webp", 4, 3, "طقم صواني تقديم بلاستيك", "Nesting Serving Tray Set", "317", "317", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 256),
			new ProdSeed("kitchen", "SKU-DK-257", "/products/glass-fruit-bowl-with-gold-pedestal-442", "/products/dk-442.webp", 4.4, 70, "بولة فاكهة زجاج بقاعدة دهبي", "Glass Fruit Bowl with Gold Pedestal", "804", "804", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 257),
			new ProdSeed("kitchen", "SKU-DK-258", "/products/hexagonal-glass-snack-divider-with-deer-handle-gold-panel-225", "/products/dk-225.webp", 4.7, 11, "مقسمة تسالي زجاج مسدسة بيد غزالة بلوحة دهبي", "Hexagonal Glass Snack Divider with Deer Handle, Gold Panel", "863", "863", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 258),
			new ProdSeed("kitchen", "SKU-DK-259", "/products/heart-dessert-cups-with-tray-581", "/products/dk-581.webp", 4.4, 49, "طقم كاسات حلويات قلب بصينية ذهب", "Heart Dessert Cups with Tray", "2184", "2184", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 259),
			new ProdSeed("kitchen", "SKU-DK-260", "/products/silver-single-tier-crystal-serving-stand-code-63-48-908", "/products/dk-908.webp", 4.8, 6, "شيالة كريستال دور واحد فضي كود 63-48", "Silver Single-Tier Crystal Serving Stand Code 63-48", "788", "788", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 260),
			new ProdSeed("home-decor", "SKU-DK-261", "/products/spice-jar-rack-set-320", "/products/dk-320.webp", 4.7, 28, "طقم برطمانات بهارات بحامل", "Spice Jar Rack Set", "1484", "1979", "خصم 25٪", "-25%", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "عرض", "Sale", "", "", false, 261),
			new ProdSeed("home-decor", "SKU-DK-262", "/products/english-7-piece-pastel-spice-jar-set-with-metal-rack-model-2-643", "/products/dk-643.webp", 4.6, 17, "طقم توابل 7 قطع بحامل معدني – ألوان", "English: 7-Piece Pastel Spice Jar Set with Metal Rack – Model 243", "1725", "1725", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 262),
			new ProdSeed("home-decor", "SKU-DK-263", "/products/rotating-marble-spice-rack-code-12-747", "/products/dk-747.webp", 4.7, 6, "طقم توابل ماربل دوار كود 12", "Rotating Marble Spice Rack, Code 12", "920", "1725", "خصم 47٪", "-47%", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "عرض", "Sale", "", "", false, 263),
			new ProdSeed("home-decor", "SKU-DK-264", "/products/two-tier-spice-jar-rack-black-jars-326", "/products/dk-326.webp", 4.3, 55, "ستاند بهارات بطبقتين وبرطمانات سوداء", "Two-Tier Spice Jar Rack, Black Jars", "1385", "1957", "خصم 29٪", "-29%", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "عرض", "Sale", "", "", false, 264),
			new ProdSeed("home-decor", "SKU-DK-265", "/products/4-piece-legume-storage-jar-set-with-wooden-lids-995", "/products/dk-995.webp", 4.2, 6, "طقم برطمانات بقوليات 4 قطع بغطاء خشب", "4-Piece Legume Storage Jar Set with Wooden Lids", "587", "587", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 265),
			new ProdSeed("home-decor", "SKU-DK-266", "/products/basma-spice-jar-set-7-pieces-983", "/products/dk-983.webp", 4.4, 10, "طقم توابل بصمة 7 قطع", "Basma Spice Jar Set 7 Pieces", "2157", "2157", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", true, 266),
			new ProdSeed("home-decor", "SKU-DK-267", "/products/legume-storage-canister-with-wooden-lid-996", "/products/dk-996.webp", 4.7, 6, "حافظة بقوليات بغطاء خشب", "Legume Storage Canister with Wooden Lid", "225", "225", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 267),
			new ProdSeed("home-decor", "SKU-DK-268", "/products/stainless-steel-spice-rack-set-337", "/products/dk-337.webp", 4.2, 18, "ستاند بهارات ستانلس 12 برطمان بغطا شفاف", "Stainless Steel Spice Rack Set", "1484", "1902", "خصم 22٪", "-22%", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "عرض", "Sale", "", "", false, 268),
			new ProdSeed("home-decor", "SKU-DK-269", "/products/rotating-spice-rack-code-49-749", "/products/dk-749.webp", 4.5, 6, "طقم توابل دوار كود 49", "Rotating Spice Rack, Code 49", "805", "1610", "خصم 50٪", "-50%", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "عرض", "Sale", "", "", false, 269),
			new ProdSeed("home-decor", "SKU-DK-270", "/products/stackable-food-carrier-tiffin-318", "/products/dk-318.webp", 4.4, 5, "حلة أكل بطبقات", "Stackable Food Carrier Tiffin", "1724", "1724", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 270),
			new ProdSeed("kitchen", "SKU-DK-271", "/products/12-in-1-steam-mop-717", "/products/dk-717.webp", 4.3, 34, "مكنسة بخار ارشا متعددة الوظائف 12 في 1", "12-in-1 Steam Mop", "4715", "4715", "", "", "أو 786 ج.م/شهر على 6 شهور بدون فوائد", "or 786 EGP/month for 6 months, interest free", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 271),
			new ProdSeed("kitchen", "SKU-DK-272", "/products/steam-cleaner-denx-718", "/products/dk-718.webp", 4.6, 15, "جهاز بخار دينكس 1500w", "Steam Cleaner DENX", "4485", "4485", "", "", "أو 748 ج.م/شهر على 6 شهور بدون فوائد", "or 748 EGP/month for 6 months, interest free", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 272),
			new ProdSeed("kitchen", "SKU-DK-273", "/products/digital-air-fryer-13l-574", "/products/dk-574.webp", 4.4, 13, "قلاية هوا ديجيتال ١٣ لتر", "Digital Air Fryer 13L", "4599", "4599", "", "", "أو 766 ج.م/شهر على 6 شهور بدون فوائد", "or 766 EGP/month for 6 months, interest free", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 273),
			new ProdSeed("kitchen", "SKU-DK-274", "/products/cordless-vacuum-cleaner-575", "/products/dk-575.webp", 4.5, 4, "مكنسة شفط لاسلكية", "Cordless Vacuum Cleaner", "5634", "5634", "", "", "أو 939 ج.م/شهر على 6 شهور بدون فوائد", "or 939 EGP/month for 6 months, interest free", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 274),
			new ProdSeed("kitchen", "SKU-DK-275", "/products/double-wall-glass-electric-kettle-1319", "/products/dk-1319.webp", 4.6, 22, "كاتيل بايركس دبل جلاس أرشيا", "Double Wall Glass Electric Kettle", "1582", "1582", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 275),
			new ProdSeed("kitchen", "SKU-DK-276", "/products/electric-kettle-2l-566", "/products/dk-566.webp", 4.5, 21, "غلاية كهربا 2 لتر", "Electric Kettle 2L", "1609", "1609", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 276),
			new ProdSeed("kitchen", "SKU-DK-277", "/products/retro-electric-kettle-1290", "/products/dk-1290.webp", 4.7, 12, "غلاية بديل سميج", "Retro Electric Kettle", "1392", "1392", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", true, 277),
			new ProdSeed("kitchen", "SKU-DK-278", "/products/6l-wi-fi-air-fryer-1254", "/products/dk-1254.webp", 4.2, 11, "ايرفراير 6 لتر واي فاي", "6L Wi-Fi Air Fryer", "2847", "2847", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 278),
			new ProdSeed("kitchen", "SKU-DK-279", "/products/air-fryer-with-manual-dial-637", "/products/dk-637.webp", 4.4, 29, " ايرفراير ( قلاية هوائية ) سلفر كريست ", "Air Fryer with Manual Dial", "2128", "2128", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 279),
			new ProdSeed("kitchen", "SKU-DK-280", "/products/electric-stand-mixer-1322", "/products/dk-1322.webp", 4.3, 20, "عجان أرشيا كهربائي 1500 وات", "Electric Stand Mixer", "9804", "9804", "", "", "أو 1634 ج.م/شهر على 6 شهور بدون فوائد", "or 1634 EGP/month for 6 months, interest free", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 280),
			new ProdSeed("home-decor", "SKU-DK-281", "/products/water-filter-vacuum-cleaner-black-grey-636", "/products/dk-636.webp", 4.4, 25, "مكنسة كهربا اوركا بلس 102 كاملة", "Water Filter Vacuum Cleaner, Black & Grey", "4945", "4945", "", "", "أو 824 ج.م/شهر على 6 شهور بدون فوائد", "or 824 EGP/month for 6 months, interest free", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 281),
			new ProdSeed("home-decor", "SKU-DK-282", "/products/wet-dry-vacuum-cleaner-1900w-orca-clear-tank-710", "/products/dk-710.webp", 4.2, 40, "مكنسة اوركا 1900 وات جاف ومياه", "Wet & Dry Vacuum Cleaner 1900W, Orca, Clear Tank", "3680", "3680", "", "", "أو 613 ج.م/شهر على 6 شهور بدون فوائد", "or 613 EGP/month for 6 months, interest free", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 282),
			new ProdSeed("home-decor", "SKU-DK-283", "/products/rectangular-mop-bucket-with-handle-and-2-refills-979", "/products/dk-979.webp", 4.3, 10, "جردل مسح مستطيل بيد و2 غيار", "Rectangular Mop Bucket with Handle and 2 Refills", "1007", "1007", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 283),
			new ProdSeed("home-decor", "SKU-DK-284", "/products/telescopic-sponge-floor-mop-443", "/products/dk-443.webp", 4.4, 17, "ممسحة أرضية إسفنج تليسكوبي", "Telescopic Sponge Floor Mop", "574", "574", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 284),
			new ProdSeed("home-decor", "SKU-DK-285", "/products/arshia-steam-cleane-635", "/products/dk-635.webp", 4.6, 30, "جهاز تنظيف بالبخار أرشيا 3306 | منظف بخار للارضيات والمطبخ Arshia Steam Cleaner", "Arshia Steam Cleane", "2415", "2415", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 285),
			new ProdSeed("home-decor", "SKU-DK-286", "/products/wet-dry-vacuum-cleaner-1900w-orca-clear-tank-708", "/products/dk-708.webp", 4.1, 24, "مكنسة اوركا لشفط الأتربة ومياه", "Wet & Dry Vacuum Cleaner 1900W, Orca, Clear Tank", "3680", "3680", "", "", "أو 613 ج.م/شهر على 6 شهور بدون فوائد", "or 613 EGP/month for 6 months, interest free", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 286),
			new ProdSeed("home-decor", "SKU-DK-287", "/products/4-in-1-stick-vacuum-with-mop-649", "/products/dk-649.webp", 4.5, 25, "مكنسة ارشا 4 في 1 مع ممسحة موب", "4-in-1 Stick Vacuum with Mop", "4025", "4025", "", "", "أو 671 ج.م/شهر على 6 شهور بدون فوائد", "or 671 EGP/month for 6 months, interest free", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 287),
			new ProdSeed("home-decor", "SKU-DK-288", "/products/wet-dry-vacuum-cleaner-1900w-orca-101-709", "/products/dk-709.webp", 4.5, 28, "مكنسة اوركا 101 الاصلية", "Wet & Dry Vacuum Cleaner 1900W, Orca 101", "3680", "3680", "", "", "أو 613 ج.م/شهر على 6 شهور بدون فوائد", "or 613 EGP/month for 6 months, interest free", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", true, 288),
			new ProdSeed("home-decor", "SKU-DK-289", "/products/flat-mop-with-bucket-579", "/products/dk-579.webp", 4.5, 37, "مكنسة شطافة مع سطل", "Flat Mop with Bucket", "1034", "1034", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 289),
			new ProdSeed("home-decor", "SKU-DK-290", "/products/water-filter-vacuum-cleaner-black-purple-638", "/products/dk-638.webp", 4.4, 27, "مكنسة اوركا بلس كاملة", "Water Filter Vacuum Cleaner, Black & Purple", "4945", "4945", "", "", "أو 824 ج.م/شهر على 6 شهور بدون فوائد", "or 824 EGP/month for 6 months, interest free", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 290),
			new ProdSeed("home-decor", "SKU-DK-291", "/products/crystal-basket-tissue-box-and-organizer-set-886", "/products/dk-886.webp", 4.6, 5, "طقم باسكت وعلبة منديل ومنظم كريستال", "Crystal Basket, Tissue Box and Organizer Set", "1034", "1034", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 291),
			new ProdSeed("home-decor", "SKU-DK-292", "/products/complete-triple-crystal-basket-set-134", "/products/dk-134.webp", 4.8, 5, "طقم باسكت استرس ثلاثي كريستال كامل", "Complete Triple Crystal Basket Set", "1149", "1149", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 292),
			new ProdSeed("home-decor", "SKU-DK-293", "/products/tissue-box-and-waste-bin-set-with-flower-accent-241", "/products/dk-241.webp", 4.4, 5, "طقم علبة مناديل وسلة", "Tissue Box and Waste Bin Set with Flower Accent", "340", "340", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 293),
			new ProdSeed("home-decor", "SKU-DK-294", "/products/crystal-tissue-box-and-holder-set-131", "/products/dk-131.webp", 4.4, 5, "طقم علبة مناديل وحامل كريستال دهبي", "Crystal Tissue Box and Holder Set", "489", "489", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 294),
			new ProdSeed("home-decor", "SKU-DK-295", "/products/gold-wire-bin-and-tissue-box-set-243", "/products/dk-243.webp", 4.2, 5, "طقم سلة سلك وعلبة مناديل دهبي", "Gold Wire Bin and Tissue Box Set", "1323", "1323", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 295),
			new ProdSeed("home-decor", "SKU-DK-296", "/products/toothbrush-holder-with-flower-1000", "/products/dk-1000.webp", 3.8, 6, "منظم فرش أسنان بوردة", "Toothbrush Holder with Flower", "156", "156", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 296),
			new ProdSeed("home-decor", "SKU-DK-297", "/products/basket-tissue-box-set-with-gold-metal-frame-929", "/products/dk-929.webp", 4.6, 5, "طقم باسكت بعلبة المناديل معدن كادر ذهبي", "Basket & Tissue Box Set with Gold Metal Frame", "1149", "1149", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "", "", "", "", false, 297),
			new ProdSeed("home-decor", "SKU-DK-298", "/products/bohemia-czech-crystal-candle-holder-783", "/products/dk-783.webp", 4.8, 6, "شمعدان كريستال بوهيمي تشيكي", "Bohemia Czech Crystal Candle Holder", "897", "897", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 298),
			new ProdSeed("home-decor", "SKU-DK-299", "/products/bohemia-czech-crystal-clock-frame-779", "/products/dk-779.webp", 4.2, 6, "برواز كريستال بساعة بوهيمي تشيكي", "Bohemia Czech Crystal Clock Frame", "897", "897", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", true, 299),
			new ProdSeed("home-decor", "SKU-DK-300", "/products/small-crystal-teddy-bear-figurine-891", "/products/dk-891.webp", 4.2, 5, "تحفة كريستال دبدوب صغير", "Small Crystal Teddy Bear Figurine", "98", "98", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 300),
			new ProdSeed("home-decor", "SKU-DK-301", "/products/candle-holder-code-3629s-802", "/products/dk-802.webp", 3.5, 6, "شمعدان كود 3629s", "Candle Holder Code 3629s", "840", "840", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 301),
			new ProdSeed("home-decor", "SKU-DK-302", "/products/luxe-artificial-peach-blossom-bunch-964", "/products/dk-964.webp", 5, 5, "مجموعة خوخ لوكس", "Luxe Artificial Peach Blossom Bunch", "161", "161", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 302),
			new ProdSeed("home-decor", "SKU-DK-303", "/products/colorful-crystal-flower-code-63-67-917", "/products/dk-917.webp", 4.3, 6, "وردة كريستال ملونة كود 63-67", "Colorful Crystal Flower Code 63-67", "357", "357", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 303),
			new ProdSeed("home-decor", "SKU-DK-304", "/products/gallery-copper-flower-candle-holder-code-4033l-816", "/products/dk-816.webp", 4.3, 6, "وردة جاليري نحاس كود 4033L", "Gallery Copper Flower Candle Holder Code 4033L", "1116", "1116", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 304),
			new ProdSeed("home-decor", "SKU-DK-305", "/products/brass-serving-stand-code-9437-1-799", "/products/dk-799.webp", 4.5, 6, "شيالة نحاس كود 9437-1", "Brass Serving Stand Code 9437-1", "1179", "1179", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 305),
			new ProdSeed("home-decor", "SKU-DK-306", "/products/bohemia-czech-crystal-square-candle-holder-786", "/products/dk-786.webp", 4.8, 6, "شمعدان كريستال مربع بوهيمي تشيكي", "Bohemia Czech Crystal Square Candle Holder", "1783", "1783", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 306),
			new ProdSeed("home-decor", "SKU-DK-307", "/products/dense-artificial-mango-leaf-bunch-968", "/products/dk-968.webp", 4, 5, "مجموعة شجر مانجو كثيفة", "Dense Artificial Mango Leaf Bunch", "104", "104", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 307),
			new ProdSeed("home-decor", "SKU-DK-308", "/products/led-touch-table-lamp-832", "/products/dk-832.webp", 4.8, 5, "أباجورة ليد تاتش", "LED Touch Table Lamp", "229", "229", "", "", "", "", "شحن مجاني للطلبات فوق ٥٠٠ ج.م", "Free shipping over 500 EGP", "الأكثر مبيعاً", "Best seller", "", "", false, 308));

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
			// الكتالوج بيتمم المنتجات الناقصة بس، فإعادة النشر تضيف الجديد من غير تكرار.
			boolean freshCatalog = products.count() == 0;
			log.info(freshCatalog ? "Seeding demo catalog" : "Completing demo catalog with missing products");

			java.util.Map<String, Category> bySlug = new java.util.HashMap<>();
			for (CatSeed c : CATEGORIES) {
				bySlug.put(c.slug(), ensureCategory(categories, c.slug(), c.ar(), c.en(), c.order()));
			}

			for (ProdSeed p : PRODUCTS) {
				Category cat = bySlug.get(p.cat());
				if (cat == null) {
					continue;
				}
				if (!freshCatalog && products.findBySku(p.sku()).isPresent()) {
					continue;
				}
				Product e = new Product();
				e.setCategory(cat);
				e.setSku(p.sku());
				e.setProductHref(p.href());
				e.setImageUrl(p.img());
				e.setRating(p.rating());
				e.setReviewCount(p.reviews());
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

			if (slides.count() == 0) {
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
			}

			if (tiles.count() == 0) {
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
			}

			if (mids.count() == 0) {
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
