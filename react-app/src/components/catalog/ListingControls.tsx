import { FontAwesomeIcon } from '@fortawesome/react-fontawesome'
import { faSliders, faXmark } from '@fortawesome/free-solid-svg-icons'
import type { ProductFacets, ProductFilterState, ProductSortKey } from '../../types/catalog'
import type { Lang } from '../../types/home'
import { msg } from '../../i18n/translations'
import { localized } from '../../utils/localized'
import { SORT_KEYS } from '../../api/fetchCatalog'

type Chip = { key: string; label: string; onRemove: () => void }

type ChipsProps = {
  lang: Lang
  filters: ProductFilterState
  activeCategoryIds: number[]
  facets: ProductFacets | null
  onToggleCategory: (id: number) => void
  onPriceRange: (min: number | null, max: number | null) => void
  onRating: (value: number | null) => void
  onDiscount: (value: number | null) => void
  onClearAll: () => void
}

/** شرائح الفلاتر المختارة فوق الشبكة — كل شريحة قابلة للإزالة. */
export function ActiveFilterChips({
  lang,
  filters,
  activeCategoryIds,
  facets,
  onToggleCategory,
  onPriceRange,
  onRating,
  onDiscount,
  onClearAll,
}: ChipsProps) {
  const t = msg(lang).catalog.filters
  const locale = msg(lang).common.numberLocale
  const chips: Chip[] = []

  if (activeCategoryIds.length > 0) {
    for (const id of activeCategoryIds) {
      const cat = facets?.categories.find((c) => c.id === id)
      chips.push({
        key: `cat-${id}`,
        label: cat ? localized(cat.titleAr, cat.titleEn, lang) : `#${id}`,
        onRemove: () => onToggleCategory(id),
      })
    }
  }

  if (filters.minPrice != null || filters.maxPrice != null) {
    const min = filters.minPrice != null ? filters.minPrice.toLocaleString(locale) : '0'
    const max = filters.maxPrice != null ? filters.maxPrice.toLocaleString(locale) : '∞'
    chips.push({
      key: 'price',
      label: `${min} – ${max}`,
      onRemove: () => onPriceRange(null, null),
    })
  }

  if (filters.minRating != null) {
    chips.push({
      key: 'rating',
      label: `${filters.minRating}★ ${t.ratingAndUp}`,
      onRemove: () => onRating(null),
    })
  }

  if (filters.minDiscount != null) {
    chips.push({
      key: 'offer',
      label:
        filters.minDiscount <= 1
          ? t.onSaleOnly
          : t.discountAndUp.replace('{n}', String(filters.minDiscount)),
      onRemove: () => onDiscount(null),
    })
  }

  if (chips.length === 0) return null

  return (
    <div className="raya-active-chips">
      <span className="raya-active-chips__title">{t.activeTitle}</span>
      <div className="raya-active-chips__list">
        {chips.map((chip) => (
          <button
            key={chip.key}
            type="button"
            className="raya-active-chip"
            onClick={chip.onRemove}
            aria-label={`${t.remove}: ${chip.label}`}
          >
            <span dir={chip.key === 'price' ? 'ltr' : undefined}>{chip.label}</span>
            <FontAwesomeIcon icon={faXmark} aria-hidden />
          </button>
        ))}
        <button type="button" className="raya-active-chips__clear" onClick={onClearAll}>
          {t.clearAll}
        </button>
      </div>
    </div>
  )
}

type ToolbarProps = {
  lang: Lang
  total: number
  shown: number
  sort: ProductSortKey
  onSort: (value: ProductSortKey) => void
  onOpenFilters: () => void
  activeCount: number
}

/** شريط النتائج: العدد، الترتيب، وزر الفلاتر على الموبايل. */
export function ListingToolbar({
  lang,
  total,
  shown,
  sort,
  onSort,
  onOpenFilters,
  activeCount,
}: ToolbarProps) {
  const t = msg(lang).catalog.filters
  const locale = msg(lang).common.numberLocale

  const sortLabel = (key: ProductSortKey) => {
    switch (key) {
      case 'price-asc':
        return t.sortPriceAsc
      case 'price-desc':
        return t.sortPriceDesc
      case 'rating-desc':
        return t.sortRating
      case 'discount-desc':
        return t.sortDiscount
      case 'title-asc':
        return t.sortTitle
      default:
        return t.sortDefault
    }
  }

  return (
    <div className="raya-listing-toolbar">
      <div className="raya-listing-toolbar__count">
        <strong>{total.toLocaleString(locale)}</strong> {msg(lang).catalog.productsCount}
        {shown < total ? (
          <span className="raya-listing-toolbar__shown">
            · {t.showingOf.replace('{shown}', String(shown)).replace('{total}', String(total))}
          </span>
        ) : null}
      </div>

      <div className="raya-listing-toolbar__actions">
        <button type="button" className="raya-filters-btn" onClick={onOpenFilters}>
          <FontAwesomeIcon icon={faSliders} aria-hidden />
          {t.mobileOpen}
          {activeCount > 0 ? <span className="raya-filters-btn__badge">{activeCount}</span> : null}
        </button>

        <label className="raya-sort">
          <span className="raya-sort__label">{t.sortLabel}</span>
          <select
            className="form-select form-select-sm raya-sort__select"
            value={sort}
            onChange={(e) => onSort(e.target.value as ProductSortKey)}
          >
            {SORT_KEYS.map((key) => (
              <option key={key} value={key}>
                {sortLabel(key)}
              </option>
            ))}
          </select>
        </label>
      </div>
    </div>
  )
}
