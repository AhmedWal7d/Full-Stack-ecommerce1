import { useCallback, useEffect, useRef, useState } from 'react'
import { Link } from 'react-router-dom'
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome'
import { faChevronLeft, faChevronRight } from '@fortawesome/free-solid-svg-icons'
import type { HomeProduct, Lang } from '../../types/home'
import { pathWithLang } from '../../routing/langLink'
import { ProductCard } from './ProductCard'

type Props = {
  title: string
  kicker?: string
  ctaLabel?: string
  ctaHref?: string
  products: HomeProduct[]
  lang: Lang
  countdown?: boolean
}

function useCountdown(active: boolean) {
  const [left, setLeft] = useState(() => secondsToMidnight())
  useEffect(() => {
    if (!active) return undefined
    const id = window.setInterval(() => setLeft(secondsToMidnight()), 1000)
    return () => window.clearInterval(id)
  }, [active])
  return left
}

function secondsToMidnight() {
  const now = new Date()
  const end = new Date(now)
  end.setHours(24, 0, 0, 0)
  return Math.max(0, Math.floor((end.getTime() - now.getTime()) / 1000))
}

function fmt(total: number) {
  const h = Math.floor(total / 3600)
  const m = Math.floor((total % 3600) / 60)
  const s = total % 60
  return [h, m, s].map((n) => String(n).padStart(2, '0')).join(':')
}

export function ProductRail({ title, kicker, ctaLabel, ctaHref, products, lang, countdown }: Props) {
  const trackRef = useRef<HTMLDivElement | null>(null)
  const left = useCountdown(Boolean(countdown))

  const scrollBy = useCallback((dir: 'prev' | 'next') => {
    const el = trackRef.current
    if (!el) return
    const card = el.querySelector<HTMLElement>('.dk-rail__item')
    const step = card ? card.offsetWidth + 14 : Math.round(el.clientWidth * 0.7)
    // في RTL يكون «التالي» باتجاه اليسار، فالإشارة تنعكس وإلا لا يتحرك الشريط.
    const rtl = window.getComputedStyle(el).direction === 'rtl'
    const sign = dir === 'next' ? 1 : -1
    el.scrollBy({ left: sign * step * (rtl ? -1 : 1), behavior: 'smooth' })
  }, [])

  if (!products.length) return null

  return (
    <section className="dk-section">
      <div className="dk-shell">
        <div className="dk-section__head">
          <div className="dk-section__titles">
            {kicker ? <span className="dk-section__kicker">{kicker}</span> : null}
            <h2 className="dk-section__title">{title}</h2>
          </div>
          <div className="d-flex align-items-center gap-3">
            {countdown ? (
              <span className="dk-countdown">
                <small>تنتهي خلال</small>
                {fmt(left)}
              </span>
            ) : null}
            {ctaHref && ctaLabel ? (
              <Link to={pathWithLang(ctaHref, lang)} className="dk-section__link">
                {ctaLabel}
                <FontAwesomeIcon icon={lang === 'ar' ? faChevronLeft : faChevronRight} className="fa-xs" />
              </Link>
            ) : null}
          </div>
        </div>

        <div className="dk-rail">
          <button
            type="button"
            className="dk-rail__nav dk-rail__nav--prev d-none d-md-grid"
            aria-label="السابق"
            onClick={() => scrollBy('prev')}
          >
            <FontAwesomeIcon icon={lang === 'ar' ? faChevronRight : faChevronLeft} className="fa-sm" />
          </button>
          <button
            type="button"
            className="dk-rail__nav dk-rail__nav--next d-none d-md-grid"
            aria-label="التالي"
            onClick={() => scrollBy('next')}
          >
            <FontAwesomeIcon icon={lang === 'ar' ? faChevronLeft : faChevronRight} className="fa-sm" />
          </button>

          <div ref={trackRef} className="dk-rail__track">
            {products.map((p) => (
              <div key={p.id} className="dk-rail__item">
                <ProductCard product={p} lang={lang} />
              </div>
            ))}
          </div>
        </div>
      </div>
    </section>
  )
}
