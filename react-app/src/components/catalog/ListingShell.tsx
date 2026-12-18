import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import type {
  ProductFacets,
  ProductFilterState,
  ProductSortKey,
} from '../../types/catalog'
import type { HomeProduct, Lang } from '../../types/home'
import { msg } from '../../i18n/translations'
import { FilterSidebar } from './FilterSidebar'
import { ActiveFilterChips, ListingToolbar } from './ListingControls'
import { ProductGrid } from './ProductGrid'

export interface Crumb {
  label: string
  to?: string
}

type Props = {
  lang: Lang
  title: string
  subtitle?: string
  crumbs: Crumb[]
  products: HomeProduct[]
  total: number
  facets: ProductFacets | null
  filters: ProductFilterState
  activeCategoryIds: number[]
  loading: boolean
  facetsLoading: boolean
  error: string | null
  hasMore: boolean
  onShowMore: () => void
  onToggleCategory: (id: number) => void
  onSelectAllCategories: () => void
  onPriceRange: (min: number | null, max: number | null) => void
  onRating: (value: number | null) => void
  onDiscount: (value: number | null) => void
  onClearAll: () => void
  onSort: (value: ProductSortKey) => void
  activeCount: number
  emptyTitle?: string
  emptyBody?: string
  suggestions?: { label: string; to: string }[]
}

/**
 * تخطيط صفحة قائمة منتجات: عنوان، شريط جانبي بالفلاتر (يُفتح كدرج على الموبايل)،
 * شريط ترتيب، شرائح الفلاتر المختارة، ثم شبكة المنتجات.
 */
export function ListingShell({
  lang,
  title,
  subtitle,
  crumbs,
  products,
  total,
  facets,
  filters,
  activeCategoryIds,
  loading,
  facetsLoading,
  error,
  hasMore,
  onShowMore,
  onToggleCategory,
  onSelectAllCategories,
  onPriceRange,
  onRating,
  onDiscount,
  onClearAll,
  onSort,
  activeCount,
  emptyTitle,
  emptyBody,
  suggestions,
}: Props) {
  const [drawerOpen, setDrawerOpen] = useState(false)
  const t = msg(lang).catalog.filters

  useEffect(() => {
    if (!drawerOpen) return
    const onKey = (e: KeyboardEvent) => {
      if (e.key === 'Escape') setDrawerOpen(false)
    }
    document.addEventListener('keydown', onKey)
    document.body.classList.add('raya-no-scroll')
    return () => {
      document.removeEventListener('keydown', onKey)
      document.body.classList.remove('raya-no-scroll')
    }
  }, [drawerOpen])

  return (
    <>
      <header className="raya-listing-hero">
        <div className="container-fluid raya-container">
          <nav aria-label="breadcrumb" className="raya-listing-hero__crumbs">
            <ol className="breadcrumb mb-0">
              {crumbs.map((c, i) => (
                <li
                  key={`${c.label}-${i}`}
                  className={`breadcrumb-item ${i === crumbs.length - 1 ? 'active' : ''}`}
                  aria-current={i === crumbs.length - 1 ? 'page' : undefined}
                >
                  {c.to ? <Link to={c.to}>{c.label}</Link> : c.label}
                </li>
              ))}
            </ol>
          </nav>
          <div className="raya-listing-hero__row">
            <div>
              <h1 className="raya-listing-hero__title">{title}</h1>
              {subtitle ? <p className="raya-listing-hero__subtitle">{subtitle}</p> : null}
            </div>
            <span className="raya-listing-hero__badge">
              {total.toLocaleString(msg(lang).common.numberLocale)} {msg(lang).catalog.productsCount}
            </span>
          </div>
        </div>
      </header>

      <div className="container-fluid raya-container py-4">
        <div className="row g-4">
          <aside
            className={`col-lg-3 raya-listing-aside ${drawerOpen ? 'is-open' : ''}`}
            aria-label={t.title}
          >
            <div className="raya-listing-aside__inner">
              <FilterSidebar
                lang={lang}
                facets={facets}
                filters={filters}
                activeCategoryIds={activeCategoryIds}
                onToggleCategory={onToggleCategory}
                onSelectAllCategories={onSelectAllCategories}
                onPriceRange={onPriceRange}
                onRating={onRating}
                onDiscount={onDiscount}
                onClearAll={() => {
                  onClearAll()
                  setDrawerOpen(false)
                }}
                onClose={() => setDrawerOpen(false)}
                facetsLoading={facetsLoading}
              />
            </div>
          </aside>

          {drawerOpen ? (
            <button
              type="button"
              className="raya-drawer-backdrop"
              aria-label={t.close}
              onClick={() => setDrawerOpen(false)}
            />
          ) : null}

          <div className="col-lg-9">
            <ListingToolbar
              lang={lang}
              total={total}
              shown={products.length}
              sort={filters.sort}
              onSort={onSort}
              onOpenFilters={() => setDrawerOpen(true)}
              activeCount={activeCount}
            />

            <ActiveFilterChips
              lang={lang}
              filters={filters}
              activeCategoryIds={activeCategoryIds}
              facets={facets}
              onToggleCategory={onToggleCategory}
              onPriceRange={onPriceRange}
              onRating={onRating}
              onDiscount={onDiscount}
              onClearAll={onClearAll}
            />

            {error ? (
              <div className="alert alert-danger" role="alert">
                {error}
              </div>
            ) : (
              <ProductGrid
                lang={lang}
                products={products}
                loading={loading}
                total={total}
                onClearFilters={onClearAll}
                onShowMore={onShowMore}
                hasMore={hasMore}
                emptyTitle={emptyTitle}
                emptyBody={emptyBody}
                suggestions={suggestions}
              />
            )}
          </div>
        </div>
      </div>
    </>
  )
}
