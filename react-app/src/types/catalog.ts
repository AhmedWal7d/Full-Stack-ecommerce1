/** استجابة `GET /api/web/categories` */
export interface WebStoreCategory {
  id: number
  slug: string
  titleAr: string
  titleEn: string
}

/** ترتيب قائمة المنتجات — نفس قيم `sort` في الـ API. */
export type ProductSortKey =
  | 'default'
  | 'price-asc'
  | 'price-desc'
  | 'rating-desc'
  | 'discount-desc'
  | 'title-asc'

/**
 * فلاتر قائمة المنتجات كما تُرسل للـ API.
 * `categoryIds = null` يعني «استخدم الافتراضي» (تصنيف الصفحة أو كل التصنيفات)،
 * أما `[]` فتعني «كل التصنيفات» صراحةً.
 */
export interface ProductFilterState {
  categoryIds: number[] | null
  minPrice: number | null
  maxPrice: number | null
  minRating: number | null
  minDiscount: number | null
  sort: ProductSortKey
}

export interface ProductFacetCategory {
  id: number
  slug: string
  titleAr: string
  titleEn: string
  count: number
}

export interface ProductFacetPrice {
  min: number
  max: number
  selectedMin: number | null
  selectedMax: number | null
}

export interface ProductFacetRating {
  minRating: number
  count: number
}

export interface ProductFacetOffer {
  minDiscountPercent: number
  count: number
}

/** استجابة `GET /api/web/products/facets` — عدّادات الشريط الجانبي. */
export interface ProductFacets {
  total: number
  price: ProductFacetPrice
  categories: ProductFacetCategory[]
  ratings: ProductFacetRating[]
  offers: ProductFacetOffer[]
}
