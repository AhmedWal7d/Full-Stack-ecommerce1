import { lazy, Suspense, useState, type FormEvent } from 'react'
import { Link } from 'react-router-dom'
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome'
import {
  faChevronDown,
  faCircleQuestion,
  faHeadset,
  faPaperPlane,
  faUserShield,
} from '@fortawesome/free-solid-svg-icons'
import { postContact } from '../api/postContact'
import { useLang } from '../context/LangContext'
import { msg } from '../i18n/translations'
import { pathWithLang } from '../routing/langLink'
import { toast } from 'sonner'

// Leaflet and its CSS are ~150 KB, so the map is split into its own chunk and
// only downloaded when the contact page asks for it.
const CairoMap = lazy(() => import('../components/map/CairoMap').then((m) => ({ default: m.CairoMap })))

const COPY = {
  ar: {
    kicker: 'تواصل معانا',
    title: 'إحنا هنا عشان نساعدك',
    lead:
      'سؤال عن منتج، متابعة طلب، أو اقتراح يخلي دكان أحسن؟ اكتبلنا الرسالة وهتوصل لفريقنا مباشرة، ' +
      'وبنرد عليها بنفسنا — مش برد آلي.',
    cards: [
      { icon: faPaperPlane, title: 'رسالة مباشرة', body: 'الفورم في نفس الصفحة دي هو أسرع طريقة توصلك بينا.' },
      { icon: faCircleQuestion, title: 'أسئلة شائعة', body: 'الشحن، الدفع، الإرجاع والتوصيل — كلهم تحت في نفس الصفحة.' },
      { icon: faUserShield, title: 'بياناتك في أمان', body: 'بنستخدم بياناتك للرد على رسالتك بس، ومش بنشاركها مع حد.' },
    ],
    formTitle: 'ابعتلنا رسالة',
    formHint: 'كل الحقول المعلَّمة بـ * مطلوبة. اكتب رقم طلبك لو رسالتك عن طلب قديم.',
    successNote: 'وصلتنا رسالتك. لو محتاج رد سريع، ابعتلنا تاني بنفس الموضوع وهنعرفها.',
    faqKicker: 'أسئلة شائعة',
    faqTitle: 'أغلب اللي بيسأل عنه الناس',
    faq: [
      {
        q: 'الشحن مجاني؟',
        a: 'أيوه، الشحن مجاني للطلبات فوق ٥٠٠ ج.م. لو طلبك أقل من كده، ابعتهولنا في الرسالة وهنقولك تكلفة الشحن لمحافظتك قبل ما تأكد الطلب.',
      },
      {
        q: 'بتبيعوا إيه بالظبط؟',
        a: 'أدوات المطبخ والطهي والتخزين، أدوات السفرة والضيافة، ديكور البيت والإنارة، مستلزمات الحمّام والتنظيف، وكمان أجهزة صغيرة. وكل ده متقسم على تصنيفات واضحة في المتجر.',
      },
      {
        q: 'التوصيل بياخد قد إيه؟',
        a: 'من ٢ لـ ٤ أيام عمل لكل محافظات مصر، وبيتم الاتصال بك قبل التسليم.',
      },
      {
        q: 'الدفع بيتم إزاي؟',
        a: 'الدفع بيتم أونلاين من خلال بوابة دفع آمنة عند إتمام الطلب. مفيش أي بيانات كارت بتتخزن عندنا.',
      },
      {
        q: 'أقدر أرجّع المنتج؟',
        a: 'أيوه، خلال ١٤ يوم من الاستلام ولو المنتج في حالته الأصلية. اكتبلنا في الفورم وهنرتب الإرجاع معاك.',
      },
      {
        q: 'أتابع طلبي إزاي؟',
        a: 'ابعتلنا رقم الطلب من الفورم أو من صفحة حسابك، وهنرد عليك بحالة الشحنة وميعاد التوصيل المتوقع.',
      },
      {
        q: 'بتوصلوا لكل المحافظات؟',
        a: 'أيوه، بنوصل لكل محافظات مصر. المحافظات البعيدة ممكن تاخد يوم زيادة.',
      },
    ],
    backToStore: 'رجوع للمتجر',
    mapKicker: 'على الخريطة',
    mapTitle: 'شوف أي عنوان في القاهرة على الخريطة',
    mapLead:
      'اكتب اسم الشارع أو المنطقة، أو دوس على أي نقطة في الخريطة، وهتظهرلك المكان وإحداثياته، ' +
      'وتقدر تنسخ الإحداثيات أو تفتحها في خرائط جوجل.',
    mapLoading: 'بنحمّل الخريطة…',
  },
  en: {
    kicker: 'Contact us',
    title: 'We are here to help',
    lead:
      'A question about a product, an order update, or an idea to make Dakkan better? Write it here and it reaches ' +
      'our team directly — we answer ourselves, not with a bot.',
    cards: [
      { icon: faPaperPlane, title: 'A direct message', body: 'The form on this page is the fastest way to reach us.' },
      { icon: faCircleQuestion, title: 'Common questions', body: 'Shipping, payment, returns and delivery are answered further down this page.' },
      { icon: faUserShield, title: 'Your data stays safe', body: 'We use your details only to reply, and never share them.' },
    ],
    formTitle: 'Send us a message',
    formHint: 'Fields marked * are required. Add your order number if the message is about an old order.',
    successNote: 'Your message arrived. If you need a faster reply, send it again with the same subject and we will find it.',
    faqKicker: 'FAQ',
    faqTitle: 'What people ask us most',
    faq: [
      {
        q: 'Is shipping free?',
        a: 'Yes, shipping is free on orders over 500 EGP. Below that, send us the order in a message and we will tell you the shipping cost for your governorate before you confirm.',
      },
      {
        q: 'What do you sell?',
        a: 'Kitchen and cookware, storage and organisation, tableware and serving pieces, home decor and lighting, bathroom and cleaning supplies, plus small appliances — all split into clear categories in the store.',
      },
      {
        q: 'How long does delivery take?',
        a: '2 to 4 working days to every governorate in Egypt, with a call before the courier arrives.',
      },
      {
        q: 'How do I pay?',
        a: 'Payment happens online through a secure checkout gateway. No card details are stored on our side.',
      },
      {
        q: 'Can I return something?',
        a: 'Yes, within 14 days of delivery as long as the item is in its original condition. Send us a message and we will arrange the return.',
      },
      {
        q: 'How do I follow my order?',
        a: 'Send the order number through the form or check your account page, and we will reply with the shipment status and expected delivery.',
      },
      {
        q: 'Do you deliver everywhere?',
        a: 'Yes, to every governorate in Egypt. Farther governorates can take one extra day.',
      },
    ],
    backToStore: 'Back to the store',
    mapKicker: 'On the map',
    mapTitle: 'See any Cairo address on the map',
    mapLead:
      'Type a street or district, or click any point on the map, and you will see the place and its coordinates. ' +
      'Copy them, or open the point in Google Maps.',
    mapLoading: 'Loading the map…',
  },
} as const

export function ContactPage() {
  const { lang } = useLang()
  const p = msg(lang).pages.contact
  const t = COPY[lang]
  const [name, setName] = useState('')
  const [email, setEmail] = useState('')
  const [phone, setPhone] = useState('')
  const [subject, setSubject] = useState('')
  const [message, setMessage] = useState('')
  const [busy, setBusy] = useState(false)
  const [sent, setSent] = useState(false)

  const onSubmit = async (e: FormEvent) => {
    e.preventDefault()
    setBusy(true)
    try {
      await postContact({
        name,
        email,
        phone: phone.trim() || undefined,
        subject: subject.trim() || undefined,
        message,
      })
      toast.success(p.success)
      setSent(true)
      setMessage('')
      setSubject('')
    } catch (err) {
      toast.error(err instanceof Error ? err.message : p.sendFailed)
    } finally {
      setBusy(false)
    }
  }

  return (
    <div className="dk-page dk-contact">
      <section className="dk-page-hero dk-page-hero--contact">
        <div className="dk-shell">
          <div className="dk-page-hero__inner">
            <span className="dk-section__kicker">{t.kicker}</span>
            <h1 className="dk-page-hero__title">{t.title}</h1>
            <p className="dk-page-hero__lead">{t.lead}</p>
          </div>
        </div>
      </section>

      <section className="dk-section">
        <div className="dk-shell">
          <div className="dk-contact__grid">
            <div className="dk-contact__side">
              {t.cards.map((c) => (
                <div key={c.title} className="dk-contact-card">
                  <span className="dk-contact-card__icon">
                    <FontAwesomeIcon icon={c.icon} />
                  </span>
                  <div>
                    <strong className="dk-contact-card__title">{c.title}</strong>
                    <p className="dk-contact-card__body">{c.body}</p>
                  </div>
                </div>
              ))}

              <div className="dk-contact__note">
                <FontAwesomeIcon icon={faHeadset} />
                <span>
                  {lang === 'ar'
                    ? 'بنرد على الرسائل خلال يوم عمل واحد في المتوسط.'
                    : 'We reply to messages within one working day on average.'}
                </span>
              </div>
            </div>

            <form onSubmit={(e) => void onSubmit(e)} className="dk-form-card">
              <div className="dk-form-card__head">
                <h2 className="dk-form-card__title">{t.formTitle}</h2>
                <p className="dk-form-card__hint">{t.formHint}</p>
              </div>

              <div className="dk-form-grid">
                <div className="mb-3">
                  <label className="form-label" htmlFor="cf-name">
                    {p.name} *
                  </label>
                  <input
                    id="cf-name"
                    className="form-control"
                    value={name}
                    onChange={(e) => setName(e.target.value)}
                    required
                    autoComplete="name"
                  />
                </div>
                <div className="mb-3">
                  <label className="form-label" htmlFor="cf-email">
                    {p.email} *
                  </label>
                  <input
                    id="cf-email"
                    type="email"
                    className="form-control"
                    value={email}
                    onChange={(e) => setEmail(e.target.value)}
                    required
                    autoComplete="email"
                  />
                </div>
                <div className="mb-3">
                  <label className="form-label" htmlFor="cf-phone">
                    {p.phone}
                  </label>
                  <input
                    id="cf-phone"
                    type="tel"
                    className="form-control"
                    value={phone}
                    onChange={(e) => setPhone(e.target.value)}
                    autoComplete="tel"
                  />
                </div>
                <div className="mb-3">
                  <label className="form-label" htmlFor="cf-subject">
                    {p.subject}
                  </label>
                  <input
                    id="cf-subject"
                    className="form-control"
                    value={subject}
                    onChange={(e) => setSubject(e.target.value)}
                  />
                </div>
              </div>

              <div className="mb-3">
                <label className="form-label" htmlFor="cf-msg">
                  {p.message} *
                </label>
                <textarea
                  id="cf-msg"
                  className="form-control"
                  rows={5}
                  value={message}
                  onChange={(e) => setMessage(e.target.value)}
                  required
                />
              </div>

              <button type="submit" className="dk-btn-primary w-100" disabled={busy}>
                {busy ? '…' : p.submit}
                <FontAwesomeIcon icon={faPaperPlane} className="fa-sm" />
              </button>

              {sent ? <p className="dk-form-card__done">{t.successNote}</p> : null}
            </form>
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
          <p className="dk-contact__lead">{t.mapLead}</p>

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

      <section className="dk-section dk-section--sand">
        <div className="dk-shell">
          <div className="dk-section__head">
            <div className="dk-section__titles">
              <span className="dk-section__kicker">{t.faqKicker}</span>
              <h2 className="dk-section__title">{t.faqTitle}</h2>
            </div>
          </div>

          <div className="dk-faq">
            {t.faq.map((item) => (
              <details key={item.q} className="dk-faq__item">
                <summary className="dk-faq__q">
                  <span>{item.q}</span>
                  <FontAwesomeIcon icon={faChevronDown} className="dk-faq__chevron fa-xs" />
                </summary>
                <p className="dk-faq__a">{item.a}</p>
              </details>
            ))}
          </div>

          <p className="dk-faq__back">
            <Link to={pathWithLang('/', lang)} className="dk-section__link">
              {t.backToStore}
            </Link>
          </p>
        </div>
      </section>
    </div>
  )
}
