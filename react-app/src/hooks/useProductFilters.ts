import { useCallback, useMemo } from 'react'
import { useSearchParams } from 'react-router-dom'
import type { ProductFilterState, ProductSortKey } from '../types/catalog'
import { SORT_KEYS } from '../api/fetchCatalog'

const CAT = 'cat'
const MIN = 'min'
const MAX = 'max'
const RATE = 'rate'
const OFF = 'off'
const SORT = 'sort'

function toNumber(raw: string | null): number | null {
  if (raw == null || raw.trim() === '') return null
  const n = Number(raw)
  return Number.isFinite(n) && n >= 0 ? n : null
}

/** `null` = لم يُحدَّد (استخدم الافتراضي) — `[]` = كل التصنيفات صراحةً. */
function readCategoryIds(params: URLSearchParams): number[] | null {
  if (!params.has(CAT)) return null
  const raw = params.get(CAT) ?? ''
  return raw
    .split(',')
    .map((x) => Number(x.trim()))
    .filter((n) => Number.isFinite(n) && n > 0)
}

function readSort(params: URLSearchParams): ProductSortKey {
  const raw = params.get(SORT) ?? ''
  return (SORT_KEYS as string[]).includes(raw) ? (raw as ProductSortKey) : 'default'
}

export interface ProductFiltersApi {
  filters: ProductFilterState
  /** الفلاتر الفعّالة (بعد حل التصنيف الافتراضي للصفحة). */
  resolved: (defaultCategoryIds: number[]) => ProductFilterState & { categoryIds: number[] }
  /** `baseIds` = التصنيفات الافتراضية للصفحة حين لا يوجد `cat` في الـ URL. */
  toggleCategory: (id: number, baseIds?: number[]) => void
  selectAllCategories: () => void
  setPriceRange: (min: number | null, max: number | null) => void
  setMinRating: (value: number | null) => void
  setMinDiscount: (value: number | null) => void
  setSort: (value: ProductSortKey) => void
  clearAll: () => void
  activeCount: (defaultCategoryIds: number[]) => number
}

/**
 * حالة الفلاتر محفوظة في الـ URL (تُشارك وتُستعاد مع الرجوع/التقدّم)،
 * مع الحفاظ على `lang` وبقية المعاملات مثل `q`.
 */
export function useProductFilters(): ProductFiltersApi {
  const [params, setParams] = useSearchParams()

  const filters = useMemo<ProductFilterState>(
    () => ({
      categoryIds: readCategoryIds(params),
      minPrice: toNumber(params.get(MIN)),
      maxPrice: toNumber(params.get(MAX)),
      minRating: toNumber(params.get(RATE)),
      minDiscount: toNumber(params.get(OFF)),
      sort: readSort(params),
    }),
    [params],
  )

  const patch = useCallback(
    (changes: Record<string, string | null>) => {
      setParams(
        (prev) => {
          const next = new URLSearchParams(prev)
          for (const [key, value] of Object.entries(changes)) {
            if (value == null || value === '') {
              if (value === '') next.set(key, '')
              else next.delete(key)
            } else {
              next.set(key, value)
            }
          }
          return next
        },
        { replace: true },
      )
    },
    [setParams],
  )

  const resolved = useCallback(
    (defaultCategoryIds: number[]) => {
      const ids = filters.categoryIds ?? defaultCategoryIds
      return { ...filters, categoryIds: ids }
    },
    [filters],
  )

  const toggleCategory = useCallback(
    (id: number, baseIds: number[] = []) => {
      setParams(
        (prev) => {
          const next = new URLSearchParams(prev)
          const current = readCategoryIds(prev) ?? baseIds
          const has = current.includes(id)
          const result = has ? current.filter((x) => x !== id) : [...current, id]
          next.set(CAT, result.join(','))
          return next
        },
        { replace: true },
      )
    },
    [setParams],
  )

  const selectAllCategories = useCallback(() => patch({ [CAT]: '' }), [patch])

  const setPriceRange = useCallback(
    (min: number | null, max: number | null) =>
      patch({
        [MIN]: min != null && min > 0 ? String(min) : null,
        [MAX]: max != null && max > 0 ? String(max) : null,
      }),
    [patch],
  )

  const setMinRating = useCallback(
    (value: number | null) => patch({ [RATE]: value != null && value > 0 ? String(value) : null }),
    [patch],
  )

  const setMinDiscount = useCallback(
    (value: number | null) => patch({ [OFF]: value != null && value > 0 ? String(value) : null }),
    [patch],
  )

  const setSort = useCallback(
    (value: ProductSortKey) => patch({ [SORT]: value === 'default' ? null : value }),
    [patch],
  )

  const clearAll = useCallback(
    () => patch({ [CAT]: '', [MIN]: null, [MAX]: null, [RATE]: null, [OFF]: null, [SORT]: null }),
    [patch],
  )

  const activeCount = useCallback(
    (defaultCategoryIds: number[]) => {
      const ids = filters.categoryIds ?? defaultCategoryIds
      let count = 0
      if (ids.length > 0) count += 1
      if (filters.minPrice != null || filters.maxPrice != null) count += 1
      if (filters.minRating != null) count += 1
      if (filters.minDiscount != null) count += 1
      return count
    },
    [filters],
  )

  return {
    filters,
    resolved,
    toggleCategory,
    selectAllCategories,
    setPriceRange,
    setMinRating,
    setMinDiscount,
    setSort,
    clearAll,
    activeCount,
  }
}
