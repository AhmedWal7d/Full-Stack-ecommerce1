import { useCallback, useRef } from 'react'
import { Link } from 'react-router-dom'
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome'
import {
  faChevronLeft,
  faChevronRight,
  faArrowLeft,
  faArrowRight,
} from '@fortawesome/free-solid-svg-icons'
import type { CategorySlideItem, Lang } from '../../types/home'
import { localized } from '../../utils/localized'
import { pathWithLang } from '../../routing/langLink'

type Props = {
  items: CategorySlideItem[]
  counts: Record<string, number>
  lang: Lang
}

export function CategoryShowcase({ items, counts, lang }: Props) {
  const ref = useRef<HTMLDivElement | null>(null)

  const scrollBy = useCallback((dir: 'prev' | 'next') => {
    const el = ref.current
    if (!el) return
    const card = el.querySelector<HTMLElement>('.dk-cat-card')
    const step = card ? card.offsetWidth + 14 : Math.round(el.clientWidth * 0.7)
    // في RTL يكون «التالي» باتجاه اليسار، فالإشارة تنعكس وإلا لا يتحرك الشريط.
    const rtl = window.getComputedStyle(el).direction === 'rtl'
    const sign = dir === 'next' ? 1 : -1
    el.scrollBy({ left: sign * step * (rtl ? -1 : 1), behavior: 'smooth' })
  }, [])

  if (!items.length) return null

  return (
    <section className="dk-section dk-section--sand">
      <div className="dk-shell">
        <div className="dk-section__head">
          <div className="dk-section__titles">
            <span className="dk-section__kicker">ابدأ من هنا</span>
            <h2 className="dk-section__title">تسوّق حسب التصنيف</h2>
          </div>
          <div className="d-flex align-items-center gap-2">
            <button
              type="button"
              className="dk-icon-btn d-none d-md-grid"
              aria-label="السابق"
              onClick={() => scrollBy('prev')}
            >
              <FontAwesomeIcon icon={lang === 'ar' ? faChevronRight : faChevronLeft} className="fa-sm" />
            </button>
            <button
              type="button"
              className="dk-icon-btn d-none d-md-grid"
              aria-label="التالي"
              onClick={() => scrollBy('next')}
            >
              <FontAwesomeIcon icon={lang === 'ar' ? faChevronLeft : faChevronRight} className="fa-sm" />
            </button>
            <Link to={pathWithLang('/c/offers', lang)} className="dk-section__link ms-2">
              عرض الكل
              <FontAwesomeIcon icon={lang === 'ar' ? faArrowLeft : faArrowRight} className="fa-xs" />
            </Link>
          </div>
        </div>

        <div className="dk-cats" ref={ref}>
          {items.map((item) => {
            const label = localized(item.titleAr, item.titleEn, lang)
            const slug = item.slug && item.slug.length > 0 ? item.slug : null
            const to = pathWithLang(slug ? `/c/${slug}` : '/c/offers', lang)
            const count = slug ? counts[slug] ?? 0 : 0
            return (
              <Link key={item.id} to={to} className="dk-cat-card">
                <img src={item.imageUrl} alt="" loading="lazy" />
                <span className="dk-cat-card__veil" />
                <span className="dk-cat-card__icon">
                  <FontAwesomeIcon icon={faChevronLeft} className="fa-xs" />
                </span>
                <div className="dk-cat-card__body">
                  <h3 className="dk-cat-card__title">{label}</h3>
                  <span className="dk-cat-card__count">
                    {count > 0 ? `${count} منتج` : 'تصفّح المجموعة'}
                  </span>
                </div>
              </Link>
            )
          })}
        </div>
      </div>
    </section>
  )
}
