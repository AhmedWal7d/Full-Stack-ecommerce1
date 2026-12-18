import { useEffect, useMemo, useRef, useState } from 'react'
import { useSearchParams } from 'react-router-dom'
import { fetchWebFacets, fetchWebSearch, WEB_SEARCH_MIN_CHARS } from '../api/fetchCatalog'
import { useLang } from '../context/LangContext'
import { msg } from '../i18n/translations'
import { pathWithLang } from '../routing/langLink'
import { useProductFilters } from '../hooks/useProductFilters'
import { ListingShell } from '../components/catalog/ListingShell'
import type { ProductFacets } from '../types/catalog'
import type { HomeProduct } from '../types/home'

const PAGE_SIZE = 12
const SEARCH_LIMIT = 50

export function SearchPage() {
  const { lang } = useLang()
  const [params] = useSearchParams()
  const qRaw = params.get('q') ?? ''
  const q = useMemo(() => qRaw.trim(), [qRaw])
  const ps = msg(lang).pages.search

  const {
    filters,
    toggleCategory,
    selectAllCategories,
    setPriceRange,
    setMinRating,
    setMinDiscount,
    setSort,
    clearAll,
    activeCount,
  } = useProductFilters()

  const [products, setProducts] = useState<HomeProduct[]>([])
  const [facets, setFacets] = useState<ProductFacets | null>(null)
  const [loading, setLoading] = useState(false)
  const [facetsLoading, setFacetsLoading] = useState(false)
  const [error, setError] = useState<string | null>(null)
  const [visible, setVisible] = useState(PAGE_SIZE)
  const requestSeq = useRef(0)

  const activeCategoryIds = filters.categoryIds ?? []
  const filterKey = `${activeCategoryIds.join(',')}|${filters.minPrice ?? ''}|${filters.maxPrice ?? ''}|${
    filters.minRating ?? ''
  }|${filters.minDiscount ?? ''}|${filters.sort}`

  useEffect(() => {
    if (q.length < WEB_SEARCH_MIN_CHARS) {
      setProducts([])
      setFacets(null)
      setLoading(false)
      return
    }
    const controller = new AbortController()
    const seq = ++requestSeq.current
    setLoading(true)
    setFacetsLoading(true)
    setError(null)

    Promise.all([
      fetchWebSearch(lang, q, SEARCH_LIMIT, controller.signal, filters, activeCategoryIds),
      fetchWebFacets(lang, filters, activeCategoryIds, controller.signal, q).catch(() => null),
    ])
      .then(([list, facetData]) => {
        if (controller.signal.aborted || seq !== requestSeq.current) return
        setProducts(list)
        setFacets(facetData)
        setVisible(PAGE_SIZE)
      })
      .catch((e: unknown) => {
        if (controller.signal.aborted || seq !== requestSeq.current) return
        setError(e instanceof Error ? e.message : ps.loadError)
      })
      .finally(() => {
        if (controller.signal.aborted || seq !== requestSeq.current) return
        setLoading(false)
        setFacetsLoading(false)
      })

    return () => controller.abort()
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [q, lang, filterKey])

  const total = Math.max(facets?.total ?? 0, products.length)
  const shortQuery = q.length < WEB_SEARCH_MIN_CHARS

  const suggestions = (facets?.categories ?? [])
    .slice(0, 6)
    .map((c) => ({
      label: lang === 'ar' ? c.titleAr : c.titleEn,
      to: pathWithLang(`/c/${c.slug}`, lang),
    }))

  return (
    <ListingShell
      lang={lang}
      title={ps.title}
      subtitle={shortQuery ? ps.emptyQuery : `${ps.subtitle} «${q}»`}
      crumbs={[{ label: msg(lang).common.home, to: pathWithLang('/', lang) }, { label: ps.title }]}
      products={products.slice(0, visible)}
      total={shortQuery ? 0 : total}
      facets={shortQuery ? null : facets}
      filters={filters}
      activeCategoryIds={activeCategoryIds}
      loading={loading}
      facetsLoading={facetsLoading}
      error={error}
      hasMore={visible < products.length}
      onShowMore={() => setVisible((v) => v + PAGE_SIZE)}
      onToggleCategory={(id) => toggleCategory(id, [])}
      onSelectAllCategories={selectAllCategories}
      onPriceRange={setPriceRange}
      onRating={setMinRating}
      onDiscount={setMinDiscount}
      onClearAll={clearAll}
      onSort={setSort}
      activeCount={activeCount([])}
      emptyTitle={
        shortQuery
          ? undefined
          : lang === 'ar'
            ? `مفيش نتائج لـ «${q}»`
            : `No results for “${q}”`
      }
      emptyBody={
        shortQuery
          ? undefined
          : lang === 'ar'
            ? 'جرّب كلمة أقصر أو اسم ماركة، أو ابدأ من التصنيفات دي:'
            : 'Try a shorter word or a brand name, or start from these categories:'
      }
      suggestions={shortQuery ? undefined : suggestions}
    />
  )
}
