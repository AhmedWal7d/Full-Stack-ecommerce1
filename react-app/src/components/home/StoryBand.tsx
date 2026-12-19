import { Link } from 'react-router-dom'
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome'
import { faArrowLeft, faArrowRight, faCheck } from '@fortawesome/free-solid-svg-icons'
import type { Lang } from '../../types/home'
import { pathWithLang } from '../../routing/langLink'

type Props = {
  lang: Lang
  images: string[]
}

const COPY = {
  ar: {
    kicker: 'قصة دكان',
    title: 'بنختار كل حاجة كأنها لبيتنا',
    body:
      'دكان بدأ من فكرة بسيطة: البيت المصري يستحق أدوات تفضل معاه سنين، بسعر عاقل وخدمة محترمة. ' +
      'بنختار المنتجات واحدة واحدة، وبنبص على الخامة والتفاصيل قبل ما تنزل المتجر، وبنكتب كل حاجة على صفحة المنتج قبل ما تسأل.',
    points: ['اختيار يدوي لكل منتج', 'أسعار واضحة بدون مفاجآت', 'توصيل لكل محافظات مصر'],
    cta: 'اعرف أكتر عننا',
    badgeTitle: 'خدمة من القلب',
    badgeText: 'بنرد على كل رسالة',
  },
  en: {
    kicker: 'The Dakkan story',
    title: 'We pick everything as if it were for our own home',
    body:
      'Dakkan started from one simple idea: a home deserves things that last, at a fair price, with service that respects you. ' +
      'We choose products one by one, look at the material and the details before they reach the store, and write everything on the product page before you have to ask.',
    points: ['Hand-picked products', 'Clear prices, no surprises', 'Delivery to every governorate'],
    cta: 'More about us',
    badgeTitle: 'Service with heart',
    badgeText: 'We answer every message',
  },
} as const

/** شريط تحريري (Editorial) بين أقسام الصفحة الرئيسية. */
export function StoryBand({ lang, images }: Props) {
  const t = COPY[lang]
  const arrow = lang === 'ar' ? faArrowLeft : faArrowRight
  const [big, small] = [images[0], images[1] ?? images[0]]
  if (!big) return null

  return (
    <section className="dk-story">
      <div className="dk-shell">
        <div className="dk-story__grid">
          <div className="dk-story__copy">
            <span className="dk-section__kicker">{t.kicker}</span>
            <h2 className="dk-story__title">{t.title}</h2>
            <p className="dk-story__body">{t.body}</p>

            <ul className="dk-story__points">
              {t.points.map((p) => (
                <li key={p}>
                  <span className="dk-story__tick">
                    <FontAwesomeIcon icon={faCheck} className="fa-xs" />
                  </span>
                  {p}
                </li>
              ))}
            </ul>

            <Link to={pathWithLang('/about', lang)} className="dk-btn-primary">
              {t.cta}
              <FontAwesomeIcon icon={arrow} className="fa-sm" />
            </Link>
          </div>

          <div className="dk-story__media">
            <img className="dk-story__img dk-story__img--big" src={big} alt="" loading="lazy" />
            <img className="dk-story__img dk-story__img--small" src={small} alt="" loading="lazy" />
            <div className="dk-story__badge">
              <strong>{t.badgeTitle}</strong>
              <span>{t.badgeText}</span>
            </div>
          </div>
        </div>
      </div>
    </section>
  )
}
