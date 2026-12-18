import type {
  ProductFacets,
  ProductFilterState,
  ProductSortKey,
  WebStoreCategory,
} from '../types/catalog'
import type { HomeProduct, Lang } from '../types/home'
import type { ProductDetailResponse } from '../types/productDetail'

function apiBase(): string {
  const fromEnv = import.meta.env.VITE_API_BASE_URL as string | undefined
  return fromEnv?.replace(/\/$/, '') ?? ''
}

function normalizeProduct(raw: HomeProduct): HomeProduct {
  return {
    ...raw,
    categoryId: raw.categoryId ?? 0,
    rating: typeof raw.rating === 'number' ? raw.rating : Number(raw.rating),
    currentPrice: Number(raw.currentPrice),
    originalPrice: Number(raw.originalPrice),
  }
}

/** `GET /api/web/categories?lang=` */
export async function fetchWebCategories(lang: Lang): Promise<WebStoreCategory[]> {
  const base = apiBase()
  const res = await fetch(`${base}/api/web/categories?lang=${lang}`)
  if (!res.ok) {
    throw new Error(`Categories API failed: ${res.status}`)
  }
  return (await res.json()) as WebStoreCategory[]
}

export const SORT_KEYS: ProductSortKey[] = [
  'default',
  'price-asc',
  'price-desc',
  'rating-desc',
  'discount-desc',
  'title-asc',
]

/** يحوّل حالة الفلاتر إلى معاملات الـ API المشتركة بين القائمة والعدّادات. */
export function filtersToParams(
  filters: ProductFilterState,
  categoryIds: number[],
): URLSearchParams {
  const params = new URLSearchParams()
  if (categoryIds.length > 0) {
    params.set('categoryIds', categoryIds.join(','))
  }
  if (filters.minPrice != null && filters.minPrice > 0) {
    params.set('minPrice', String(filters.minPrice))
  }
  if (filters.maxPrice != null && filters.maxPrice > 0) {
    params.set('maxPrice', String(filters.maxPrice))
  }
  if (filters.minRating != null && filters.minRating > 0) {
    params.set('minRating', String(filters.minRating))
  }
  if (filters.minDiscount != null && filters.minDiscount > 0) {
    params.set('minDiscount', String(filters.minDiscount))
  }
  if (filters.sort && filters.sort !== 'default') {
    params.set('sort', filters.sort)
  }
  return params
}

export interface FetchProductsOptions {
  filters: ProductFilterState
  categoryIds: number[]
  /** 0 أو غيابه = بلا حد (الواجهة تعرض تدريجياً). */
  limit?: number
  offset?: number
  signal?: AbortSignal
}

/** `GET /api/web/products` مع فلاتر وترتيب. */
export async function fetchWebProductsFiltered(
  lang: Lang,
  options: FetchProductsOptions,
): Promise<HomeProduct[]> {
  const base = apiBase()
  const params = filtersToParams(options.filters, options.categoryIds)
  params.set('lang', lang)
  if (options.limit && options.limit > 0) {
    params.set('limit', String(options.limit))
  }
  if (options.offset && options.offset > 0) {
    params.set('offset', String(options.offset))
  }
  const res = await fetch(`${base}/api/web/products?${params.toString()}`, {
    signal: options.signal,
  })
  if (!res.ok) {
    throw new Error(`Products API failed: ${res.status}`)
  }
  const list = (await res.json()) as HomeProduct[]
  return Array.isArray(list) ? list.map(normalizeProduct) : []
}

/** `GET /api/web/products/facets` — عدّادات الشريط الجانبي لنفس الفلاتر. */
export async function fetchWebFacets(
  lang: Lang,
  filters: ProductFilterState,
  categoryIds: number[],
  signal?: AbortSignal,
  q?: string,
): Promise<ProductFacets> {
  const base = apiBase()
  const params = filtersToParams(filters, categoryIds)
  params.set('lang', lang)
  if (q && q.trim().length > 0) {
    params.set('q', q.trim())
  }
  const res = await fetch(`${base}/api/web/products/facets?${params.toString()}`, { signal })
  if (!res.ok) {
    throw new Error(`Facets API failed: ${res.status}`)
  }
  return (await res.json()) as ProductFacets
}

/** `GET /api/web/products?lang=&categoryId=` — بدون `categoryId` يرجع كل المنتجات النشطة */
export async function fetchWebProducts(
  lang: Lang,
  categoryId?: number | null,
): Promise<HomeProduct[]> {
  return fetchWebProductsFiltered(lang, {
    filters: {
      categoryIds: null,
      minPrice: null,
      maxPrice: null,
      minRating: null,
      minDiscount: null,
      sort: 'default',
    },
    categoryIds: categoryId != null && categoryId > 0 ? [categoryId] : [],
  })
}

export const WEB_SEARCH_MIN_CHARS = 2
const SEARCH_MAX_LIMIT = 50

/** `GET /api/web/search?lang=&q=&limit=` — منتجات نشطة تطابق الاسم أو SKU، مع نفس الفلاتر */
export async function fetchWebSearch(
  lang: Lang,
  q: string,
  limit = 24,
  signal?: AbortSignal,
  filters?: ProductFilterState,
  categoryIds: number[] = [],
): Promise<HomeProduct[]> {
  const trimmed = q.trim()
  if (trimmed.length < WEB_SEARCH_MIN_CHARS) {
    return []
  }
  const base = apiBase()
  const cap = Math.min(Math.max(1, limit), SEARCH_MAX_LIMIT)
  const params = filters
    ? filtersToParams(filters, categoryIds)
    : new URLSearchParams()
  params.set('lang', lang)
  params.set('q', trimmed)
  params.set('limit', String(cap))
  const res = await fetch(`${base}/api/web/search?${params.toString()}`, { signal })
  if (!res.ok) {
    throw new Error(`Search API failed: ${res.status}`)
  }
  const list = (await res.json()) as HomeProduct[]
  return Array.isArray(list) ? list.map(normalizeProduct) : []
}

/** `GET /api/web/products/slug/{slug}?lang=` — تفاصيل + منتجات ذات صلة */
export async function fetchProductDetailBySlug(
  lang: Lang,
  slug: string,
  signal?: AbortSignal,
): Promise<ProductDetailResponse> {
  const enc = encodeURIComponent(slug)
  const base = apiBase()
  const res = await fetch(`${base}/api/web/products/slug/${enc}?lang=${lang}`, { signal })
  if (res.status === 404) {
    throw new Error('NOT_FOUND')
  }
  if (!res.ok) {
    throw new Error(`Product detail failed: ${res.status}`)
  }
  const raw = (await res.json()) as ProductDetailResponse
  return {
    sku: raw.sku ?? null,
    categorySlug: raw.categorySlug ?? null,
    product: normalizeProduct(raw.product),
    related: Array.isArray(raw.related) ? raw.related.map(normalizeProduct) : [],
  }
}
