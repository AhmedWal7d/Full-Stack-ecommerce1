import { useEffect, useMemo, useState, type ReactNode } from 'react'
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome'
import {
  faChevronDown,
  faHeadset,
  faSliders,
  faStar,
  faTag,
  faXmark,
} from '@fortawesome/free-solid-svg-icons'
import type {
  ProductFacets,
  ProductFilterState,
} from '../../types/catalog'
import type { Lang } from '../../types/home'
import { msg } from '../../i18n/translations'
import { localized } from '../../utils/localized'

export interface PricePreset {
  key: 'under' | 'mid' | 'high' | 'over'
  min: number | null
  max: number | null
}

export const PRICE_PRESETS: PricePreset[] = [
  { key: 'under', min: null, max: 1000 },
  { key: 'mid', min: 1000, max: 5000 },
  { key: 'high', min: 5000, max: 15000 },
  { key: 'over', min: 15000, max: null },
]

const RATING_TIERS = [4, 3, 2]
const DISCOUNT_TIERS = [10, 25, 50]

type Props = {
  lang: Lang
  facets: ProductFacets | null
  filters: ProductFilterState
  /** التصنيفات الفعّالة الآن (بعد حل الافتراضي). */
  activeCategoryIds: number[]
  onToggleCategory: (id: number) => void
  onSelectAllCategories: () => void
  onPriceRange: (min: number | null, max: number | null) => void
  onRating: (value: number | null) => void
  onDiscount: (value: number | null) => void
  onClearAll: () => void
  onClose?: () => void
  facetsLoading?: boolean
}

function Section({
  title,
  icon,
  children,
  defaultOpen = true,
  badge,
}: {
  title: string
  icon: ReactNode
  children: ReactNode
  defaultOpen?: boolean
  badge?: string
}) {
  const [open, setOpen] = useState(defaultOpen)
  return (
    <section className={`raya-filter-section ${open ? 'is-open' : ''}`}>
      <button
        type="button"
        className="raya-filter-section__head"
        aria-expanded={open}
        onClick={() => setOpen((v) => !v)}
      >
        <span className="raya-filter-section__title">
          <span className="raya-filter-section__icon" aria-hidden>
            {icon}
          </span>
          {title}
          {badge ? <span className="raya-filter-section__badge">{badge}</span> : null}
        </span>
        <FontAwesomeIcon
          icon={faChevronDown}
          className="raya-filter-section__chevron"
          aria-hidden
        />
      </button>
      <div className="raya-filter-section__body">{children}</div>
    </section>
  )
}

/** الشريط الجانبي للفلاتر — يُستخدم في صفحة التصنيف وصفحة البحث. */
export function FilterSidebar({
  lang,
  facets,
  filters,
  activeCategoryIds,
  onToggleCategory,
  onSelectAllCategories,
  onPriceRange,
  onRating,
  onDiscount,
  onClearAll,
  onClose,
  facetsLoading = false,
}: Props) {
  const t = msg(lang).catalog.filters
  const locale = msg(lang).common.numberLocale

  const [minInput, setMinInput] = useState('')
  const [maxInput, setMaxInput] = useState('')

  useEffect(() => {
    setMinInput(filters.minPrice != null ? String(filters.minPrice) : '')
    setMaxInput(filters.maxPrice != null ? String(filters.maxPrice) : '')
  }, [filters.minPrice, filters.maxPrice])

  const priceBounds = facets?.price
  const presetActive = (p: PricePreset) =>
    (filters.minPrice ?? null) === p.min && (filters.maxPrice ?? null) === p.max

  const applyCustomPrice = () => {
    const min = minInput.trim() === '' ? null : Number(minInput)
    const max = maxInput.trim() === '' ? null : Number(maxInput)
    onPriceRange(
      min != null && Number.isFinite(min) ? min : null,
      max != null && Number.isFinite(max) ? max : null,
    )
  }

  const categories = useMemo(() => facets?.categories ?? [], [facets])
  const totalForCategories = useMemo(
    () => categories.reduce((sum, c) => sum + c.count, 0),
    [categories],
  )

  return (
    <div className="raya-filters">
      <div className="raya-filters__head">
        <span className="raya-filters__heading">
          <FontAwesomeIcon icon={faSliders} aria-hidden />
          {t.title}
        </span>
        <div className="d-flex align-items-center gap-2">
          <button type="button" className="raya-filters__clear" onClick={onClearAll}>
            {t.clearAll}
          </button>
          {onClose ? (
            <button
              type="button"
              className="raya-filters__close"
              onClick={onClose}
              aria-label={t.close}
            >
              <FontAwesomeIcon icon={faXmark} />
            </button>
          ) : null}
        </div>
      </div>

      {facetsLoading ? <div className="raya-filters__loading" aria-hidden /> : null}

      <Section title={t.categories} icon={<FontAwesomeIcon icon={faSliders} />}>
        <ul className="raya-filter-list">
          <li>
            <label className={`raya-filter-check ${activeCategoryIds.length === 0 ? 'is-checked' : ''}`}>
              <input
                type="checkbox"
                checked={activeCategoryIds.length === 0}
                onChange={onSelectAllCategories}
              />
              <span className="raya-filter-check__box" aria-hidden />
              <span className="raya-filter-check__label">{t.allCategories}</span>
              <span className="raya-filter-check__count">
                {(totalForCategories || facets?.total || 0).toLocaleString(locale)}
              </span>
            </label>
          </li>
          {categories.map((c) => {
            const checked = activeCategoryIds.includes(c.id)
            return (
              <li key={c.id}>
                <label className={`raya-filter-check ${checked ? 'is-checked' : ''}`}>
                  <input
                    type="checkbox"
                    checked={checked}
                    onChange={() => onToggleCategory(c.id)}
                  />
                  <span className="raya-filter-check__box" aria-hidden />
                  <span className="raya-filter-check__label">
                    {localized(c.titleAr, c.titleEn, lang)}
                  </span>
                  <span className="raya-filter-check__count">
                    {c.count.toLocaleString(locale)}
                  </span>
                </label>
              </li>
            )
          })}
        </ul>
      </Section>

      <Section title={t.price} icon={<FontAwesomeIcon icon={faTag} />}>
        <div className="raya-price-presets">
          {PRICE_PRESETS.map((p) => (
            <button
              key={p.key}
              type="button"
              className={`raya-chip-btn ${presetActive(p) ? 'is-active' : ''}`}
              onClick={() => onPriceRange(p.min, p.max)}
            >
              {p.key === 'under'
                ? t.priceUnder
                : p.key === 'mid'
                  ? t.priceMid
                  : p.key === 'high'
                    ? t.priceHigh
                    : t.priceOver}
            </button>
          ))}
        </div>
        <div className="raya-price-inputs">
          <input
            type="number"
            inputMode="numeric"
            min={0}
            className="form-control form-control-sm"
            placeholder={`${t.priceFrom}${priceBounds ? ` (${priceBounds.min})` : ''}`}
            aria-label={t.priceFrom}
            value={minInput}
            onChange={(e) => setMinInput(e.target.value)}
            onKeyDown={(e) => {
              if (e.key === 'Enter') applyCustomPrice()
            }}
          />
          <span className="raya-price-inputs__sep">—</span>
          <input
            type="number"
            inputMode="numeric"
            min={0}
            className="form-control form-control-sm"
            placeholder={`${t.priceTo}${priceBounds ? ` (${priceBounds.max})` : ''}`}
            aria-label={t.priceTo}
            value={maxInput}
            onChange={(e) => setMaxInput(e.target.value)}
            onKeyDown={(e) => {
              if (e.key === 'Enter') applyCustomPrice()
            }}
          />
        </div>
        <button type="button" className="raya-filter-apply" onClick={applyCustomPrice}>
          {t.apply}
        </button>
      </Section>

      <Section title={t.rating} icon={<FontAwesomeIcon icon={faStar} />}>
        <div className="raya-rating-chips">
          <button
            type="button"
            className={`raya-chip-btn ${filters.minRating == null ? 'is-active' : ''}`}
            onClick={() => onRating(null)}
          >
            {t.ratingAny}
          </button>
          {RATING_TIERS.map((tier) => {
            const count = facets?.ratings.find((r) => r.minRating === tier)?.count
            return (
              <button
                key={tier}
                type="button"
                className={`raya-chip-btn raya-chip-btn--star ${
                  filters.minRating === tier ? 'is-active' : ''
                }`}
                onClick={() => onRating(filters.minRating === tier ? null : tier)}
              >
                <span className="raya-chip-btn__stars" aria-hidden>
                  <FontAwesomeIcon icon={faStar} />
                  {tier}
                </span>
                <span className="raya-chip-btn__suffix">{t.ratingAndUp}</span>
                {count != null ? (
                  <span className="raya-chip-btn__count">({count.toLocaleString(locale)})</span>
                ) : null}
              </button>
            )
          })}
        </div>
      </Section>

      <Section title={t.offers} icon={<FontAwesomeIcon icon={faTag} />}>
        <label
          className={`raya-filter-toggle ${filters.minDiscount != null ? 'is-on' : ''}`}
        >
          <input
            type="checkbox"
            checked={filters.minDiscount != null}
            onChange={() => onDiscount(filters.minDiscount != null ? null : 1)}
          />
          <span className="raya-filter-toggle__track" aria-hidden>
            <span className="raya-filter-toggle__thumb" />
          </span>
          <span className="raya-filter-toggle__label">{t.onSaleOnly}</span>
          {facets ? (
            <span className="raya-filter-check__count">
              {(facets.offers.find((o) => o.minDiscountPercent === 1)?.count ?? 0).toLocaleString(
                locale,
              )}
            </span>
          ) : null}
        </label>
        <div className="raya-price-presets mt-2">
          {DISCOUNT_TIERS.map((tier) => {
            const count = facets?.offers.find((o) => o.minDiscountPercent === tier)?.count
            return (
              <button
                key={tier}
                type="button"
                className={`raya-chip-btn ${filters.minDiscount === tier ? 'is-active' : ''}`}
                onClick={() => onDiscount(filters.minDiscount === tier ? null : tier)}
              >
                {t.discountAndUp.replace('{n}', String(tier))}
                {count != null ? (
                  <span className="raya-chip-btn__count">({count.toLocaleString(locale)})</span>
                ) : null}
              </button>
            )
          })}
        </div>
      </Section>

      <div className="raya-filters__help">
        <span className="raya-filters__help-icon" aria-hidden>
          <FontAwesomeIcon icon={faHeadset} />
        </span>
        <div>
          <p className="raya-filters__help-title">{t.helpTitle}</p>
          <p className="raya-filters__help-body">{t.helpBody}</p>
          <a className="raya-filters__help-cta" href="tel:19900">
            {t.helpCta} · 19900
          </a>
        </div>
      </div>
    </div>
  )
}
