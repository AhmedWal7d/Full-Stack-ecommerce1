import { useState } from 'react'
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome'
import {
  faArrowLeft,
  faArrowRight,
  faCheck,
  faQuoteLeft,
  faStar,
  faTruckFast,
  faShieldHalved,
  faHeadset,
  faRotateLeft,
} from '@fortawesome/free-solid-svg-icons'
import type { Lang } from '../../types/home'

type Props = { lang: Lang }

const COPY = {
  ar: {
    brandsKicker: 'ماركات نثق بها',
    brandsTitle: 'وكلاء معتمدون لعلامات عالمية',
    brands: ['Samsung', 'LG', 'Philips', 'Bosch', 'Tefal', 'Apple', 'Xiaomi', 'Braun'],
    testiKicker: 'آراء العملاء',
    testiTitle: 'تجارب حقيقية من مشترين',
    testimonials: [
      { name: 'منة الله س.', city: 'القاهرة', text: 'الطلب وصل في يومين والتغليف ممتاز. سعر أحسن من المتاجر التانية بنفس الضمان.' },
      { name: 'أحمد ف.', city: 'الإسكندرية', text: 'اشتريت تلفزيون وخدمة التركيب كانت مجانية. المتابعة بعد البيع فرقت معايا.' },
      { name: 'سارة ع.', city: 'المنصورة', text: 'التقسيط من غير فوائد خلاني أقدر أجيب الغسالة اللي كنت مستنياها.' },
    ],
    newsKicker: 'ابق على تواصل',
    newsTitle: 'اعرف العروض أول واحد',
    newsBody: 'رسالة واحدة أسبوعيًا بأفضل العروض والمنتجات الجديدة. بدون إزعاج.',
    newsPlaceholder: 'بريدك الإلكتروني',
    newsCta: 'اشترك',
    newsDone: 'تم الاشتراك — شكرًا لك',
    services: [
      { title: 'شحن سريع', body: 'توصيل ٢-٤ أيام لكل المحافظات' },
      { title: 'ضمان أصلي', body: 'ضمان الوكيل على كل منتج' },
      { title: 'إرجاع ١٤ يوم', body: 'استرجاع مجاني لو المنتج مش مناسب' },
      { title: 'دعم ٢٤/٧', body: 'فريق خدمة عملاء على طول' },
    ],
  },
  en: {
    brandsKicker: 'Brands we trust',
    brandsTitle: 'Authorised sellers for global brands',
    brands: ['Samsung', 'LG', 'Philips', 'Bosch', 'Tefal', 'Apple', 'Xiaomi', 'Braun'],
    testiKicker: 'Customer voices',
    testiTitle: 'Real experiences from buyers',
    testimonials: [
      { name: 'Mennatallah S.', city: 'Cairo', text: 'Arrived in two days, packed well, and cheaper than other stores with the same warranty.' },
      { name: 'Ahmed F.', city: 'Alexandria', text: 'Bought a TV and installation was free. The follow-up after the sale made the difference.' },
      { name: 'Sara A.', city: 'Mansoura', text: 'The zero-interest instalments made the washing machine I wanted actually possible.' },
    ],
    newsKicker: 'Stay in touch',
    newsTitle: 'Be first to the deals',
    newsBody: 'One weekly email with the best offers and new arrivals. No noise.',
    newsPlaceholder: 'Your email address',
    newsCta: 'Subscribe',
    newsDone: 'Subscribed — thank you',
    services: [
      { title: 'Fast delivery', body: '2–4 days to every governorate' },
      { title: 'Real warranty', body: 'Agent warranty on every product' },
      { title: '14-day returns', body: 'Free return if it is not right' },
      { title: '24/7 support', body: 'A support team that answers' },
    ],
  },
} as const

/** أقسام الصفحة الرئيسية الثابتة: ماركات، آراء عملاء، خدمة، ونشرة بريدية. */
export function HomeExtras({ lang }: Props) {
  const t = COPY[lang]
  const [email, setEmail] = useState('')
  const [done, setDone] = useState(false)
  const arrow = lang === 'ar' ? faArrowLeft : faArrowRight
  const services = [
    { icon: faTruckFast, ...t.services[0] },
    { icon: faShieldHalved, ...t.services[1] },
    { icon: faRotateLeft, ...t.services[2] },
    { icon: faHeadset, ...t.services[3] },
  ] as const

  return (
    <>
      {/* 1) شريط الماركات */}
      <section className="raya-brands">
        <div className="container-fluid raya-container">
          <div className="raya-brands__head">
            <span className="raya-brands__kicker">{t.brandsKicker}</span>
            <h2 className="raya-brands__title">{t.brandsTitle}</h2>
          </div>
          <div className="raya-brands__row">
            {t.brands.map((b) => (
              <span key={b} className="raya-brands__item">
                {b}
              </span>
            ))}
          </div>
        </div>
      </section>

      {/* 2) آراء العملاء */}
      <section className="raya-testimonials">
        <div className="container-fluid raya-container">
          <div className="raya-testimonials__head">
            <span className="raya-testimonials__kicker">{t.testiKicker}</span>
            <h2 className="raya-testimonials__title">{t.testiTitle}</h2>
          </div>
          <div className="row g-3">
            {t.testimonials.map((item) => (
              <div key={item.name} className="col-md-4">
                <figure className="raya-testimonial h-100">
                  <FontAwesomeIcon icon={faQuoteLeft} className="raya-testimonial__quote" aria-hidden />
                  <blockquote className="raya-testimonial__text">{item.text}</blockquote>
                  <figcaption className="raya-testimonial__who">
                    <span className="raya-testimonial__avatar" aria-hidden>
                      {item.name.slice(0, 1)}
                    </span>
                    <span>
                      <strong>{item.name}</strong>
                      <em>{item.city}</em>
                    </span>
                    <span className="raya-testimonial__stars" aria-hidden>
                      {[0, 1, 2, 3, 4].map((i) => (
                        <FontAwesomeIcon key={i} icon={faStar} />
                      ))}
                    </span>
                  </figcaption>
                </figure>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* 3) شارات الخدمة */}
      <section className="raya-services">
        <div className="container-fluid raya-container">
          <div className="row g-3">
            {services.map((s) => (
              <div key={s.title} className="col-6 col-lg-3">
                <div className="raya-service">
                  <span className="raya-service__icon" aria-hidden>
                    <FontAwesomeIcon icon={s.icon} />
                  </span>
                  <div>
                    <strong className="raya-service__title">{s.title}</strong>
                    <p className="raya-service__body">{s.body}</p>
                  </div>
                </div>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* 4) النشرة البريدية */}
      <section className="raya-newsletter">
        <div className="container-fluid raya-container">
          <div className="raya-newsletter__card">
            <div className="raya-newsletter__copy">
              <span className="raya-newsletter__kicker">{t.newsKicker}</span>
              <h2 className="raya-newsletter__title">{t.newsTitle}</h2>
              <p className="raya-newsletter__body">{t.newsBody}</p>
            </div>
            <form
              className="raya-newsletter__form"
              onSubmit={(e) => {
                e.preventDefault()
                if (email.trim().length > 3) setDone(true)
              }}
            >
              {done ? (
                <p className="raya-newsletter__done">
                  <FontAwesomeIcon icon={faCheck} /> {t.newsDone}
                </p>
              ) : (
                <>
                  <input
                    type="email"
                    required
                    className="raya-newsletter__input"
                    placeholder={t.newsPlaceholder}
                    aria-label={t.newsPlaceholder}
                    value={email}
                    onChange={(e) => setEmail(e.target.value)}
                  />
                  <button type="submit" className="raya-newsletter__btn">
                    {t.newsCta}
                    <FontAwesomeIcon icon={arrow} aria-hidden />
                  </button>
                </>
              )}
            </form>
          </div>
        </div>
      </section>
    </>
  )
}
