import { lazy, Suspense, useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome'
import {
  faArrowLeft,
  faArrowRight,
  faCheck,
  faHeadset,
  faRotateLeft,
  faShieldHalved,
  faTruckFast,
} from '@fortawesome/free-solid-svg-icons'
import { fetchAbout } from '../api/fetchAbout'
import { useLang } from '../context/LangContext'
import { pathWithLang } from '../routing/langLink'
import { msg } from '../i18n/translations'
import type { WebAboutResponse } from '../types/site'

// Leaflet and its CSS are ~160 KB, so the map is split into its own chunk and
// only downloaded when this page asks for it.
const CairoMap = lazy(() => import('../components/map/CairoMap').then((m) => ({ default: m.CairoMap })))

const COPY = {
  ar: {
    kicker: 'من نحن',
    title: 'دكان — كل حاجة لبيتك، مختارة بعناية',
    lead:
      'دكان متجر مصري بيجمع أدوات البيت والمطبخ والتقنية في مكان واحد، بمنتجات بنختارها بنفسنا ' +
      'وبأسعار مكتوبة بوضوح من أول لحظة.',
    chips: ['توصيل ٢–٤ أيام عمل', 'إرجاع خلال ١٤ يوم', 'دفع آمن عند إتمام الطلب'],
    storyKicker: 'بداية الحكاية',
    storyTitle: 'بدأنا بسؤال واحد: ليه الشراء يبقى صعب؟',
    story: [
      'كل واحد فينا دخل متجر أونلاين وخرج مش متأكد هو اشترى إيه: صورة مش واضحة، وصف ناقص، وسعر بيتغير في الآخر، وشحن مش معروف. دكان اتعمل عشان يقلل الحيرة دي.',
      'بنشتري الكمية اللي نقدر نتابعها، وبنكتب على صفحة المنتج كل تفصيلة تهمك: المقاس، الخامة، واللي هتستلمه بالظبط. ولو في حاجة مش واضحة، بنرد على رسالتك بنفسنا.',
      'بنشتغل مع موردين بنعرفهم، وبنراجع كل شيبنجة قبل ما تنزل المتجر. اللي مش عاجبنا في الجودة مش بنعرضه.',
    ],
    stepsKicker: 'طريقة شغلنا',
    stepsTitle: 'إزاي بنختار المنتجات',
    steps: [
      { n: '01', title: 'اختيار يدوي', body: 'بنشوف المنتج بنفسنا الأول، وبنرفض أي حاجة جودتها مش مطمنة.' },
      { n: '02', title: 'وصف واضح', body: 'كل تفصيلة مكتوبة: المقاس والخامة واللي داخل العلبة، بدون مبالغة.' },
      { n: '03', title: 'متابعة بعد البيع', body: 'لو حصلت مشكلة في الطلب، بنتابعها معاك لحد ما تتحل.' },
    ],
    promiseKicker: 'وعد دكان',
    promiseTitle: 'أربع حاجات بنلتزم بيها',
    promises: [
      { icon: faTruckFast, title: 'توصيل لكل المحافظات', body: '٢–٤ أيام عمل، والشحن مجاني للطلبات فوق ٥٠٠ ج.م.' },
      { icon: faShieldHalved, title: 'دفع آمن', body: 'الدفع بيتم على بوابة دفع مشفّرة عند إتمام الطلب.' },
      { icon: faRotateLeft, title: 'إرجاع ١٤ يوم', body: 'لو المنتج مش مناسب، رجّعه خلال ١٤ يوم من الاستلام.' },
      { icon: faHeadset, title: 'دعم بيرد', body: 'رسالة واحدة على فورم التواصل وبنرد عليك بنفسنا.' },
    ],
    mapKicker: 'مكاننا على الخريطة',
    mapTitle: 'فرعنا في سيتي ستارز، مدينة نصر',
    mapLead:
      'وعلى نفس الخريطة تقدر تشوف أي عنوان في القاهرة: اكتب الشارع أو المنطقة، أو دوس على أي نقطة، ' +
      'وهتظهرلك إحداثياتها وتقدر تنسخها أو تفتحها في خرائط جوجل.',
    mapLoading: 'بنحمّل الخريطة…',
    ctaTitle: 'عندك سؤال قبل ما تشتري؟',
    ctaBody: 'ابعتلنا رسالة، أو بص على الأسئلة الشائعة — أغلب اللي بيسأل عنه الناس مكتوب هناك.',
    ctaContact: 'تواصل معانا',
    ctaShop: 'اتفرج على المتجر',
  },
  en: {
    kicker: 'About us',
    title: 'Dakkan — everything for your home, chosen with care',
    lead:
      'Dakkan is an Egyptian store that brings home, kitchen and tech essentials together, with products we pick ' +
      'ourselves and prices written clearly from the first glance.',
    chips: ['Delivery in 2–4 working days', '14-day returns', 'Secure checkout'],
    storyKicker: 'How it started',
    storyTitle: 'We started with one question: why is buying this hard?',
    story: [
      'We have all opened an online store and closed it unsure of what we bought: a blurry photo, a thin description, a price that changes at the end, shipping nobody explains. Dakkan exists to remove that doubt.',
      'We buy quantities we can actually follow, and we put every detail on the product page: size, material, and exactly what arrives. If something is still unclear, we answer the message ourselves.',
      'We work with suppliers we know and check every batch before it reaches the store. What we would not keep ourselves, we do not list.',
    ],
    stepsKicker: 'How we work',
    stepsTitle: 'How we choose products',
    steps: [
      { n: '01', title: 'Picked by hand', body: 'We look at the product ourselves first, and turn down anything we are not sure about.' },
      { n: '02', title: 'Clear descriptions', body: 'Size, material and what is in the box, written plainly with no exaggeration.' },
      { n: '03', title: 'Follow-up after the sale', body: 'If something goes wrong with an order, we stay on it with you until it is sorted.' },
    ],
    promiseKicker: 'The Dakkan promise',
    promiseTitle: 'Four things we commit to',
    promises: [
      { icon: faTruckFast, title: 'Nationwide delivery', body: '2–4 working days, and free shipping over 500 EGP.' },
      { icon: faShieldHalved, title: 'Secure payment', body: 'Payment runs on an encrypted checkout gateway.' },
      { icon: faRotateLeft, title: '14-day returns', body: 'Not right for you? Send it back within 14 days.' },
      { icon: faHeadset, title: 'Support that answers', body: 'One message through the contact form and we reply ourselves.' },
    ],
    mapKicker: 'Find us',
    mapTitle: 'Our branch at City Stars, Nasr City',
    mapLead:
      'The same map shows any Cairo address too: type a street or district, or click any point, and you will ' +
      'see its coordinates, copy them, or open the point in Google Maps.',
    mapLoading: 'Loading the map…',
    ctaTitle: 'A question before you buy?',
    ctaBody: 'Send us a message, or read the FAQ — most of what people ask is answered there.',
    ctaContact: 'Contact us',
    ctaShop: 'Browse the store',
  },
} as const

export function AboutPage() {
  const { lang } = useLang()
  const p = msg(lang).pages
  const t = COPY[lang]
  const [data, setData] = useState<WebAboutResponse | null>(null)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    let cancelled = false
    void (async () => {
      try {
        const json = await fetchAbout(lang)
        if (!cancelled) {
          setData(json)
          setError(null)
        }
      } catch {
        if (!cancelled) {
          setData(null)
          setError(p.about.loadError)
        }
      }
    })()
    return () => {
      cancelled = true
    }
  }, [lang, p.about.loadError])

  const arrow = lang === 'ar' ? faArrowLeft : faArrowRight
  const apiBody = data?.body?.trim()

  return (
    <div className="dk-page dk-about">
      <section className="dk-page-hero">
        <div className="dk-shell">
          <div className="dk-page-hero__inner">
            <span className="dk-section__kicker">{t.kicker}</span>
            <h1 className="dk-page-hero__title">{t.title}</h1>
            <p className="dk-page-hero__lead">{apiBody && apiBody.length > 0 ? apiBody : t.lead}</p>
            <ul className="dk-page-hero__chips">
              {t.chips.map((c) => (
                <li key={c}>
                  <FontAwesomeIcon icon={faCheck} className="fa-xs" />
                  {c}
                </li>
              ))}
            </ul>
          </div>
        </div>
      </section>

      <section className="dk-section">
        <div className="dk-shell">
          <div className="dk-about__story">
            <div className="dk-about__story-copy">
              <span className="dk-section__kicker">{t.storyKicker}</span>
              <h2 className="dk-section__title mb-3">{t.storyTitle}</h2>
              {t.story.map((para) => (
                <p key={para} className="dk-about__para">
                  {para}
                </p>
              ))}
              {error ? <p className="text-muted small">{error}</p> : null}
            </div>

            <div className="dk-about__steps">
              <span className="dk-section__kicker">{t.stepsKicker}</span>
              <h2 className="dk-section__title mb-3">{t.stepsTitle}</h2>
              <ol className="dk-steps">
                {t.steps.map((s) => (
                  <li key={s.n} className="dk-steps__item">
                    <span className="dk-steps__num">{s.n}</span>
                    <div>
                      <strong className="dk-steps__title">{s.title}</strong>
                      <p className="dk-steps__body">{s.body}</p>
                    </div>
                  </li>
                ))}
              </ol>
            </div>
          </div>
        </div>
      </section>

      <section className="dk-section dk-section--sand">
        <div className="dk-shell">
          <div className="dk-section__head">
            <div className="dk-section__titles">
              <span className="dk-section__kicker">{t.promiseKicker}</span>
              <h2 className="dk-section__title">{t.promiseTitle}</h2>
            </div>
          </div>
          <div className="dk-promises">
            {t.promises.map((item) => (
              <div key={item.title} className="dk-promise">
                <span className="dk-promise__icon">
                  <FontAwesomeIcon icon={item.icon} />
                </span>
                <strong className="dk-promise__title">{item.title}</strong>
                <p className="dk-promise__body">{item.body}</p>
              </div>
            ))}
          </div>
        </div>
      </section>

      <section className="dk-section">
        <div className="dk-shell">
          <div className="dk-section__head">
            <div className="dk-section__titles">
              <span className="dk-section__kicker">{t.mapKicker}</span>
              <h2 className="dk-section__title">{t.mapTitle}</h2>
            </div>
          </div>
          <p className="dk-map-lead">{t.mapLead}</p>

          <Suspense
            fallback={
              <div className="dk-map-card dk-map-card--loading">
                <p className="dk-map-status">{t.mapLoading}</p>
              </div>
            }
          >
            <CairoMap lang={lang} />
          </Suspense>
        </div>
      </section>

      <section className="dk-section">
        <div className="dk-shell">
          <div className="dk-cta-band">
            <div>
              <h2 className="dk-cta-band__title">{t.ctaTitle}</h2>
              <p className="dk-cta-band__body">{t.ctaBody}</p>
            </div>
            <div className="dk-cta-band__actions">
              <Link to={pathWithLang('/contact', lang)} className="dk-btn-primary">
                {t.ctaContact}
                <FontAwesomeIcon icon={arrow} className="fa-sm" />
              </Link>
              <Link to={pathWithLang('/c/offers', lang)} className="dk-btn-ghost">
                {t.ctaShop}
              </Link>
            </div>
          </div>
        </div>
      </section>
    </div>
  )
}
