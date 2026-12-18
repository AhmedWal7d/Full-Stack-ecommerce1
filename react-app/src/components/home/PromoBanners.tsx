import { Link } from 'react-router-dom'
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome'
import { faArrowLeft, faArrowRight } from '@fortawesome/free-solid-svg-icons'
import type { Lang, MidBanner } from '../../types/home'
import { localized } from '../../utils/localized'
import { pathWithLang } from '../../routing/langLink'

type Props = {
  banners: MidBanner[]
  lang: Lang
}

export function PromoBanners({ banners, lang }: Props) {
  if (!banners.length) return null
  return (
    <section className="dk-section">
      <div className="dk-shell">
        <div className="dk-banners">
          {banners.slice(0, 2).map((b) => (
            <Link key={b.id} to={pathWithLang(b.linkHref || '/c/offers', lang)} className="dk-banner">
              <img src={b.imageUrl} alt="" loading="lazy" />
              <div className="dk-banner__body">
                <h3 className="dk-banner__title">{localized(b.titleAr, b.titleEn, lang)}</h3>
                <span className="dk-banner__cta">
                  {lang === 'ar' ? 'اكتشف العرض' : 'See the offer'}
                  <FontAwesomeIcon icon={lang === 'ar' ? faArrowLeft : faArrowRight} className="fa-xs" />
                </span>
              </div>
            </Link>
          ))}
        </div>
      </div>
    </section>
  )
}
