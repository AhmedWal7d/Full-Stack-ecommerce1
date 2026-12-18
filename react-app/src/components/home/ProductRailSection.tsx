import { useCallback, useRef } from 'react'
import { Link } from 'react-router-dom'
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome'
import {
  faChevronLeft,
  faChevronRight,
} from '@fortawesome/free-solid-svg-icons'
import type { ChosenForYouSection, Lang } from '../../types/home'
import { localized } from '../../utils/localized'
import { pathWithLang } from '../../routing/langLink'
import { msg } from '../../i18n/translations'
import { ProductCard } from './ProductCard'

export type RailVariant = 'chosen' | 'best' | 'most'

type Props = {
  section: ChosenForYouSection
  lang: Lang
  /** كل شريط له شكل مستقل: أبيض بحدود، شريط داكن، أو خلفية زرقاء فاتحة. */
  variant?: RailVariant
}

const KICKERS: Record<RailVariant, { ar: string; en: string }> = {
  chosen: { ar: 'مختارة بعناية', en: 'Handpicked' },
  best: { ar: 'وفّر أكثر', en: 'Save more' },
  most: { ar: 'الأكثر طلباً الآن', en: 'Trending now' },
}

export function ProductRailSection({ section, lang, variant = 'chosen' }: Props) {
  const a11y = msg(lang).a11y
  const scrollerRef = useRef<HTMLDivElement | null>(null)

  const title = localized(section.sectionTitleAr, section.sectionTitleEn, lang)
  const cta = localized(section.ctaLabelAr, section.ctaLabelEn, lang)

  const scrollBy = useCallback((direction: 'prev' | 'next') => {
    const el = scrollerRef.current
    if (!el) return
    const card = el.querySelector<HTMLElement>('.raya-product-slide')
    const gap = 16
    const step = card ? card.offsetWidth + gap : Math.round(el.clientWidth * 0.72)
    const delta = direction === 'next' ? step : -step
    el.scrollBy({ left: delta, behavior: 'smooth' })
  }, [])

  if (!section.products?.length) {
    return null
  }

  const ctaHref = section.ctaHref
  const showCta = Boolean(ctaHref && cta)

  const kicker = KICKERS[variant][lang]

  return (
    <section className={`raya-rail raya-rail--${variant} mb-4`}>
      <div className="container-fluid raya-container">
        <header className="raya-rail__head">
          <div className="raya-rail__heading">
            <span className="raya-rail__kicker">{kicker}</span>
            <h2 className="raya-rail__title">{title}</h2>
          </div>
          {showCta && ctaHref ? (
            <Link
              to={pathWithLang(ctaHref, lang)}
              className="raya-rail__cta d-inline-flex align-items-center gap-2"
            >
              <span>{cta}</span>
              <FontAwesomeIcon
                icon={lang === 'ar' ? faChevronLeft : faChevronRight}
                className="small"
              />
            </Link>
          ) : null}
        </header>

        <div className="raya-product-slider-wrap position-relative">
          <button
            type="button"
            className="raya-card-nav raya-card-nav--prev d-none d-sm-flex"
            aria-label={a11y.prevSlide}
            onClick={() => scrollBy('prev')}
          >
            <FontAwesomeIcon icon={faChevronRight} className="small" />
          </button>
          <button
            type="button"
            className="raya-card-nav raya-card-nav--next d-none d-sm-flex"
            aria-label={a11y.nextSlide}
            onClick={() => scrollBy('next')}
          >
            <FontAwesomeIcon icon={faChevronLeft} className="small" />
          </button>

          <div
            ref={scrollerRef}
            className="raya-product-slider raya-product-slider--no-scrollbar d-flex gap-3 pb-1"
          >
            {section.products.map((p) => (
              <div key={p.id} className="raya-product-slide flex-shrink-0">
                <ProductCard product={p} lang={lang} />
              </div>
            ))}
          </div>
        </div>

      </div>
    </section>
  )
}
