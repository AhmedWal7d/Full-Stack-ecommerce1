import { Link } from 'react-router-dom'
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome'
import { faBoxOpen, faChevronDown, faMugHot } from '@fortawesome/free-solid-svg-icons'
import { ProductCard } from '../home/ProductCard'
import type { Lang, HomeProduct } from '../../types/home'
import { msg } from '../../i18n/translations'

type Props = {
  lang: Lang
  products: HomeProduct[]
  loading: boolean
  total: number
  onClearFilters: () => void
  onShowMore: () => void
  hasMore: boolean
  /** نص مخصص لحالة الفراغ (صفحة البحث مثلًا). */
  emptyTitle?: string
  emptyBody?: string
  suggestions?: { label: string; to: string }[]
}

function SkeletonCard() {
  return (
    <div className="raya-skeleton-card" aria-hidden>
      <div className="raya-skeleton raya-skeleton--media" />
      <div className="raya-skeleton raya-skeleton--line w-75" />
      <div className="raya-skeleton raya-skeleton--line w-100" />
      <div className="raya-skeleton raya-skeleton--line w-50" />
      <div className="raya-skeleton raya-skeleton--btn" />
    </div>
  )
}

/** شبكة المنتجات: هيكل تحميل، حالة فراغ، وزر «عرض المزيد». */
export function ProductGrid({
  lang,
  products,
  loading,
  total,
  onClearFilters,
  onShowMore,
  hasMore,
  emptyTitle,
  emptyBody,
  suggestions,
}: Props) {
  const t = msg(lang).catalog.filters

  if (loading && products.length === 0) {
    return (
      <div className="row g-3 g-md-4">
        {Array.from({ length: 8 }).map((_, i) => (
          <div key={i} className="col-6 col-md-4 col-xl-3">
            <SkeletonCard />
          </div>
        ))}
      </div>
    )
  }

  if (!loading && products.length === 0) {
    return (
      <div className="raya-empty-state">
        <span className="raya-empty-state__icon" aria-hidden>
          <FontAwesomeIcon icon={faMugHot} />
        </span>
        <h2 className="raya-empty-state__title">{emptyTitle ?? t.emptyTitle}</h2>
        <p className="raya-empty-state__body">{emptyBody ?? t.emptyBody}</p>
        {suggestions && suggestions.length > 0 ? (
          <div className="raya-empty-state__suggest d-flex flex-wrap justify-content-center gap-2 my-3">
            {suggestions.map((x) => (
              <Link key={x.to} to={x.to} className="raya-empty-chip">
                {x.label}
              </Link>
            ))}
          </div>
        ) : null}
        <button type="button" className="raya-empty-state__btn" onClick={onClearFilters}>
          <FontAwesomeIcon icon={faBoxOpen} aria-hidden />
          {t.emptyAction}
        </button>
      </div>
    )
  }

  return (
    <>
      <div className={`row g-3 g-md-4 raya-product-grid ${loading ? 'is-refreshing' : ''}`}>
        {products.map((p, i) => (
          <div
            key={p.id}
            className="col-6 col-md-4 col-xl-3 raya-grid-item"
            style={{ animationDelay: `${Math.min(i, 11) * 35}ms` }}
          >
            <ProductCard product={p} lang={lang} />
          </div>
        ))}
      </div>

      {hasMore ? (
        <div className="text-center mt-4">
          <button type="button" className="raya-show-more" onClick={onShowMore}>
            {t.showMore}
            <span className="raya-show-more__count">
              +{Math.min(12, total - products.length)}
            </span>
            <FontAwesomeIcon icon={faChevronDown} aria-hidden />
          </button>
        </div>
      ) : null}
    </>
  )
}
