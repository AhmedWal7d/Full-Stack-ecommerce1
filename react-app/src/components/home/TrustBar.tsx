import { FontAwesomeIcon } from '@fortawesome/react-fontawesome'
import {
  faHeadset,
  faShieldHalved,
  faRotateLeft,
  faTruckFast,
} from '@fortawesome/free-solid-svg-icons'
import type { Lang } from '../../types/home'

type Props = { lang: Lang }

export function TrustBar({ lang }: Props) {
  const items = [
    { icon: faTruckFast, title: lang === 'ar' ? 'توصيل سريع' : 'Fast delivery', sub: lang === 'ar' ? '٢–٤ أيام لكل المحافظات' : '2–4 days nationwide' },
    { icon: faShieldHalved, title: lang === 'ar' ? 'دفع آمن' : 'Secure payment', sub: lang === 'ar' ? 'حماية كاملة للبيانات' : 'Fully protected checkout' },
    { icon: faRotateLeft, title: lang === 'ar' ? 'إرجاع مجاني' : 'Free returns', sub: lang === 'ar' ? 'خلال ١٤ يوم من الاستلام' : 'within 14 days' },
    { icon: faHeadset, title: lang === 'ar' ? 'دعم طول اليوم' : 'Always-on support', sub: lang === 'ar' ? 'فريق دكان معاك' : 'The Dakkan team is here' },
  ]
  return (
    <section className="dk-section">
      <div className="dk-shell">
        <div className="dk-trust">
          {items.map((it) => (
            <div key={it.title} className="dk-trust__item">
              <span className="dk-trust__icon">
                <FontAwesomeIcon icon={it.icon} />
              </span>
              <div>
                <p className="dk-trust__title">{it.title}</p>
                <p className="dk-trust__sub">{it.sub}</p>
              </div>
            </div>
          ))}
        </div>
      </div>
    </section>
  )
}
