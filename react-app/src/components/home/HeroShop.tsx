import { useCallback, useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome'
import {
  faArrowLeft,
  faArrowRight,
  faPlus,
  faShieldHalved,
  faTruckFast,
  faRotateLeft,
} from '@fortawesome/free-solid-svg-icons'
import type { Lang, MainSlide } from '../../types/home'
import { localized } from '../../utils/localized'
import { pathWithLang } from '../../routing/langLink'

type Props = {
  slides: MainSlide[]
  lang: Lang
}

const AUTO_MS = 7000

export function HeroShop({ slides, lang }: Props) {
  const [index, setIndex] = useState(0)
  const [paused, setPaused] = useState(false)
  const count = slides.length

  useEffect(() => {
    if (count <= 1 || paused) return undefined
    const id = window.setInterval(() => setIndex((i) => (i + 1) % count), AUTO_MS)
    return () => window.clearInterval(id)
  }, [count, paused])

  const go = useCallback(
    (i: number) => {
      if (count === 0) return
      setIndex(((i % count) + count) % count)
    },
    [count],
  )

  if (count === 0) return null
  const slide = slides[Math.min(index, count - 1)]
  const title = localized(slide.titleAr, slide.titleEn, lang)
  const subtitle = localized(slide.subtitleAr, slide.subtitleEn, lang)
  const cta = localized(slide.ctaLabelAr, slide.ctaLabelEn, lang)
  const words = title.split(' ')
  const lead = words.slice(0, Math.max(1, words.length - 1)).join(' ')
  const accent = words.length > 1 ? words[words.length - 1] : ''

  return (
    <section className="dk-hero">
      <div className="dk-shell">
        <div className="dk-hero__grid">
          <div className="dk-hero__copy">
            <span className="dk-hero__eyebrow">
              <FontAwesomeIcon icon={faPlus} className="fa-xs" />
              {lang === 'ar' ? 'مجموعة دكان الجديدة' : 'The new Dakkan collection'}
            </span>
            <h1 className="dk-hero__title">
              {lead} {accent ? <em>{accent}</em> : null}
            </h1>
            <p className="dk-hero__sub">{subtitle}</p>

            <div className="dk-hero__cta-row">
              <Link to={pathWithLang(slide.ctaHref || '/c/offers', lang)} className="dk-btn-primary">
                {cta}
                <FontAwesomeIcon icon={lang === 'ar' ? faArrowLeft : faArrowRight} className="fa-sm" />
              </Link>
              <Link to={pathWithLang('/c/kitchen', lang)} className="dk-btn-ghost">
                {lang === 'ar' ? 'شوف كل التصنيفات' : 'Browse categories'}
              </Link>
            </div>

            <ul className="dk-hero__trust">
              <li>
                <FontAwesomeIcon icon={faTruckFast} className="fa-sm" />
                {lang === 'ar' ? 'شحن سريع' : 'Fast delivery'}
              </li>
              <li>
                <FontAwesomeIcon icon={faShieldHalved} className="fa-sm" />
                {lang === 'ar' ? 'دفع آمن' : 'Secure payment'}
              </li>
              <li>
                <FontAwesomeIcon icon={faRotateLeft} className="fa-sm" />
                {lang === 'ar' ? 'إرجاع سهل ١٤ يوم' : '14-day returns'}
              </li>
            </ul>
          </div>

          <div
            className="dk-hero__media"
            onMouseEnter={() => setPaused(true)}
            onMouseLeave={() => setPaused(false)}
          >
            <img src={slide.imageUrl} alt="" />

            <div className="dk-hero__tabs" role="tablist" aria-label="شرائح العرض">
              {slides.map((s, i) => (
                <button
                  key={s.id}
                  type="button"
                  role="tab"
                  aria-selected={i === index}
                  className={`dk-hero__tab ${i === index ? 'is-active' : ''}`}
                  onClick={() => go(i)}
                >
                  <span className="num">{String(i + 1).padStart(2, '0')}</span>
                  {localized(s.titleAr, s.titleEn, lang).split(' ').slice(0, 2).join(' ')}
                </button>
              ))}
            </div>

            <button
              type="button"
              className="dk-hero__hot"
              style={{ insetBlockStart: '38%', insetInlineStart: '24%' }}
              aria-label={lang === 'ar' ? 'تسوّق هذا المنتج' : 'Shop this product'}
              onClick={() => go(index)}
            >
              <FontAwesomeIcon icon={faPlus} className="fa-xs" />
            </button>
            <button
              type="button"
              className="dk-hero__hot"
              style={{ insetBlockStart: '62%', insetInlineStart: '62%' }}
              aria-label={lang === 'ar' ? 'تسوّق هذا المنتج' : 'Shop this product'}
              onClick={() => go(index)}
            >
              <FontAwesomeIcon icon={faPlus} className="fa-xs" />
            </button>

            <div className="dk-hero__badge">
              <span className="dk-hero__badge-icon" aria-hidden>
                <FontAwesomeIcon icon={faTruckFast} />
              </span>
              <span>
                <strong>{lang === 'ar' ? 'توصيل مجاني' : 'Free delivery'}</strong>
                <span>{lang === 'ar' ? 'للطلبات فوق ٥٠٠ ج.م' : 'on orders over 500 EGP'}</span>
              </span>
            </div>
          </div>
        </div>
      </div>
    </section>
  )
}
