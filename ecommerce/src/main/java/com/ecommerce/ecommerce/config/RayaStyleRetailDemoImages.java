package com.ecommerce.ecommerce.config;

/**
 * Demo image URLs for seeded catalog / home content — retail look similar to
 * Egyptian consumer-electronics home pages (visual reference:
 * <a href="https://www.rayashop.com/ar">Raya Shop</a>).
 * <p>
 * Assets are from {@code images.unsplash.com} (Unsplash license); we do not hotlink
 * third-party shop CDNs.
 */
public final class RayaStyleRetailDemoImages {

	private RayaStyleRetailDemoImages() {
	}

	/**
	 * صور العرض التجريبية: كانت روابط Unsplash القديمة ترجع 404 (صور محذوفة)،
	 * فنستخدم مصدرًا ثابتًا يعتمد على بذرة مشتقة من المعرّف — نفس الصورة في كل تشغيل
	 * وبلا روابط ميتة.
	 */
	private static String u(String photoId, int w, int h) {
		return "https://picsum.photos/seed/" + photoId + "/" + w + "/" + h;
	}

	/* --- Hero slider (16:7 style) --- */
	public static final String HERO_INSTALLMENTS = u("photo-1556742049-0cfed4f6a45d", 1600, 700);
	public static final String HERO_SUMMER_DEALS = u("photo-1607082348824-0ef9cfc83cbb", 1600, 700);
	public static final String HERO_ELECTRONICS = u("photo-1496187738770-257f100328e4", 1600, 700);
	public static final String HERO_KITCHEN = u("photo-1556911220-bff31c812dba", 1600, 700);
	public static final String HERO_DELIVERY = u("photo-1586528116311-c8a3cdea1892", 1600, 700);
	public static final String HERO_TV_SHOWROOM = u("photo-1593359677879-a763ccc0aea9", 1600, 700);
	public static final String HERO_MOBILE_STORE = u("photo-1511707171634-5f89776487d88", 1600, 700);

	/* --- Category strip (square) --- */
	public static final String TILE_ELECTRONICS = u("photo-1498049794561-77880e82415e", 600, 600);
	public static final String TILE_COMPUTERS = u("photo-1525543929571-2d2a245e0fdf", 600, 600);
	public static final String TILE_KITCHEN = u("photo-1556910103-58b9e84a3b1b", 600, 600);
	public static final String TILE_SMALL_APPLIANCES = u("photo-1578662996442-48f60103fc96", 600, 600);
	public static final String TILE_LARGE_APPLIANCES = u("photo-1626806787461-102c1bfa02fb", 600, 600);
	public static final String TILE_TVS = u("photo-1593784997031-e2c17d2d7614", 600, 600);
	public static final String TILE_MOBILE = u("photo-1512941937669-90a1b58e7e9c", 600, 600);
	public static final String TILE_OFFERS = u("photo-1607082349204-7496d9992f18", 600, 600);
	public static final String TILE_BEAUTY = u("photo-1596462502278-27bfdc403348", 600, 600);

	/* --- Mid banners (wide) --- */
	public static final String MID_DEAL_DAY = u("photo-1607082348824-0ef9cfc83cbb", 1200, 480);
	public static final String MID_ZERO_PERCENT = u("photo-1450101499163-c8848c66ca85", 1200, 480);
	public static final String MID_AC = u("photo-1631548611903-671aced96de2", 1200, 480);
	public static final String MID_APPLE_STYLE = u("photo-1611181346704-53f590ded888", 1200, 480);

	/* --- Product cards (square) by category theme --- */
	/** True wireless / earbuds (demo stand‑in for itel T11) */
	public static final String P_EARBUDS_DEMO = u("photo-1590658260037-6b33670e2fd6", 700, 700);

	public static final String P_MOBILE_1 = u("photo-1511707171634-5f89776487d88", 700, 700);
	public static final String P_MOBILE_2 = u("photo-1512941937669-90a1b58e7e9c", 700, 700);
	public static final String P_MOBILE_3 = u("photo-1585060544812-6b45742d762b", 700, 700);
	public static final String P_MOBILE_4 = u("photo-1601780585055-89f0c01719ac", 700, 700);
	public static final String P_MOBILE_5 = u("photo-1598327105666-5b89351aff97", 700, 700);

	public static final String P_TV_1 = u("photo-1593359677879-a763ccc0aea9", 700, 700);
	public static final String P_TV_2 = u("photo-1593784997031-e2c17d2d7614", 700, 700);
	public static final String P_TV_3 = u("photo-1578426184342-8d46a95ff531", 700, 700);
	public static final String P_TV_4 = u("photo-1461158535443-e020385c6848", 700, 700);
	public static final String P_TV_5 = u("photo-1593784997031-04f94926c6f2", 700, 700);

	public static final String P_KITCHEN_1 = u("photo-1556911220-bff31c812dba", 700, 700);
	public static final String P_KITCHEN_2 = u("photo-1574269909863-ce2a9338d82f", 700, 700);
	public static final String P_KITCHEN_3 = u("photo-1585652650111-993a426c89a8", 700, 700);
	public static final String P_KITCHEN_4 = u("photo-1556911220-e15b29be8c8f", 700, 700);
	public static final String P_KITCHEN_5 = u("photo-1586208958826-5bc6a5c73b6e", 700, 700);

	public static final String P_SMALL_1 = u("photo-1581578731548-64638b23e8a5", 700, 700);
	public static final String P_SMALL_2 = u("photo-1527515637462-cff94eecc1ac", 700, 700);
	public static final String P_SMALL_3 = u("photo-1558618666-fcd25c85cd64", 700, 700);
	public static final String P_SMALL_4 = u("photo-1585386959987-a4155224a361", 700, 700);
	public static final String P_SMALL_5 = u("photo-1522335789203-aabd1fc54bc9", 700, 700);

	public static final String P_ELEC_1 = u("photo-1498049794561-77880e82415e", 700, 700);
	public static final String P_ELEC_2 = u("photo-1505740420928-5e560c06d30e", 700, 700);
	public static final String P_ELEC_3 = u("photo-1545454675-3531c543afbc", 700, 700);
	public static final String P_ELEC_4 = u("photo-1527814050087-3793815479db", 700, 700);
	public static final String P_ELEC_5 = u("photo-1583394838336-acd544236f1e", 700, 700);
}
