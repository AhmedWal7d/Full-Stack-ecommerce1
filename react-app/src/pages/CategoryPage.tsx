import { useEffect, useMemo, useRef, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { fetchWebCategories, fetchWebFacets, fetchWebProductsFiltered } from '../api/fetchCatalog'
import { useLang } from '../context/LangContext'
import { msg } from '../i18n/translations'
import { pathWithLang } from '../routing/langLink'
import { localized } from '../utils/localized'
import { useProductFilters } from '../hooks/useProductFilters'
import { ListingShell } from '../components/catalog/ListingShell'
import type { ProductFacets, WebStoreCategory } from '../types/catalog'
import type { HomeProduct } from '../types/home'

const PAGE_SIZE = 12

type CategoryState =
  | { status: 'loading' }
  | { status: 'notFound' }
  | { status: 'ready'; category: WebStoreCategory }

export function CategoryPage() {
  const { slug } = useParams<{ slug: string }>()
  const { lang } = useLang()
  const tc = msg(lang).catalog
  const [catState, setCatState] = useState<CategoryState>({ status: 'loading' })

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
  const [loading, setLoading] = useState(true)
  const [facetsLoading, setFacetsLoading] = useState(false)
  const [error, setError] = useState<string | null>(null)
  const [visible, setVisible] = useState(PAGE_SIZE)
  /** آخر طلب بدأ — لتجاهل ردود الطلبات القديمة (تغيير فلاتر سريع). */
  const requestSeq = useRef(0)

  // slug → تصنيف (يدعم أيضًا الصيغة القديمة category-{id})
  useEffect(() => {
    if (!slug) {
      setCatState({ status: 'notFound' })
      return
    }
    let cancelled = false
    setCatState({ status: 'loading' })
    void (async () => {
      try {
        const categories = await fetchWebCategories(lang)
        if (cancelled) return
        const legacyMatch = /^category-(\d+)$/i.exec(slug)
        const legacyId = legacyMatch ? Number(legacyMatch[1]) : null
        const found =
          legacyId != null
            ? categories.find((c) => c.id === legacyId)
            : categories.find((c) => c.slug === slug)
        if (!found) {
          setCatState({ status: 'notFound' })
          return
        }
        setCatState({ status: 'ready', category: found })
      } catch {
        if (!cancelled) setCatState({ status: 'notFound' })
      }
    })()
    return () => {
      cancelled = true
    }
  }, [slug, lang])

  const category = catState.status === 'ready' ? catState.category : null
  const defaultCategoryIds = useMemo(() => (category ? [category.id] : []), [category])
  const activeCategoryIds = filters.categoryIds ?? defaultCategoryIds

  const filterKey = `${activeCategoryIds.join(',')}|${filters.minPrice ?? ''}|${filters.maxPrice ?? ''}|${
    filters.minRating ?? ''
  }|${filters.minDiscount ?? ''}|${filters.sort}`

  useEffect(() => {
    if (!category) return
    const controller = new AbortController()
    const seq = ++requestSeq.current
    const ids = filters.categoryIds ?? [category.id]
    setLoading(true)
    setFacetsLoading(true)
    setError(null)

    Promise.all([
      fetchWebProductsFiltered(lang, {
        filters,
        categoryIds: ids,
        signal: controller.signal,
      }),
      fetchWebFacets(lang, filters, ids, controller.signal).catch(() => null),
    ])
      .then(([list, facetData]) => {
        if (controller.signal.aborted || seq !== requestSeq.current) return
        setProducts(list)
        setFacets(facetData)
        setVisible(PAGE_SIZE)
      })
      .catch((e: unknown) => {
        if (controller.signal.aborted || seq !== requestSeq.current) return
        setError(e instanceof Error ? e.message : tc.loadError)
      })
      .finally(() => {
        if (controller.signal.aborted || seq !== requestSeq.current) return
        setLoading(false)
        setFacetsLoading(false)
      })

    return () => controller.abort()
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [filterKey, category?.id, lang])

  if (catState.status === 'loading') {
    return (
      <div className="container-fluid raya-container py-5 text-center">
        <div className="spinner-border text-primary" role="status">
          <span className="visually-hidden">{tc.loading}</span>
        </div>
      </div>
    )
  }

  if (catState.status === 'notFound') {
    return (
      <div className="container-fluid raya-container py-5">
        <p className="text-secondary text-center mb-4">{tc.notFound}</p>
        <div className="text-center">
          <Link to={pathWithLang('/', lang)} className="btn btn-primary">
            {msg(lang).common.home}
          </Link>
        </div>
      </div>
    )
  }

  const heading = localized(category!.titleAr, category!.titleEn, lang)
  // العدد المعروض لا يقل عن عدد الكروت الظاهرة حتى لو تأخرت العدّادات.
  const total = Math.max(facets?.total ?? 0, products.length)

  return (
    <ListingShell
      lang={lang}
      title={heading}
      crumbs={[{ label: msg(lang).common.home, to: pathWithLang('/', lang) }, { label: heading }]}
      products={products.slice(0, visible)}
      total={total}
      facets={facets}
      filters={filters}
      activeCategoryIds={activeCategoryIds}
      loading={loading}
      facetsLoading={facetsLoading}
      error={error}
      hasMore={visible < products.length}
      onShowMore={() => setVisible((v) => v + PAGE_SIZE)}
      onToggleCategory={(id) => toggleCategory(id, defaultCategoryIds)}
      onSelectAllCategories={selectAllCategories}
      onPriceRange={setPriceRange}
      onRating={setMinRating}
      onDiscount={setMinDiscount}
      onClearAll={clearAll}
      onSort={setSort}
      activeCount={activeCount(defaultCategoryIds)}
    />
  )
}
