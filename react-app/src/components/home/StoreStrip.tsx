import type { Lang } from '../../types/home'

type Props = { lang: Lang }

const STORES = [
  { name: 'بيت الأناقة', rating: 4.8, sold: '١٢٬٤٠٠', color: '#12556b' },
  { name: 'مطبخ ستايل', rating: 4.7, sold: '٩٬٣٨٠', color: '#c2703a' },
  { name: 'تِك زون', rating: 4.6, sold: '٧٬٢٥٠', color: '#3a5c8a' },
  { name: 'دكان هوم', rating: 4.9, sold: '٦٬١٠٠', color: '#4d7a52' },
  { name: 'لمسة ديكور', rating: 4.5, sold: '٤٬٩٦٠', color: '#8a4a6b' },
]

export function StoreStrip({ lang }: Props) {
  return (
    <section className="dk-section">
      <div className="dk-shell">
        <div className="dk-section__head">
          <div className="dk-section__titles">
            <span className="dk-section__kicker">شركاء دكان</span>
            <h2 className="dk-section__title">{lang === 'ar' ? 'أفضل البائعين' : 'Top sellers'}</h2>
          </div>
        </div>
        <div className="dk-stores">
          {STORES.map((s, i) => (
            <div key={s.name} className="dk-store">
              <span className="dk-store__avatar" style={{ background: s.color }}>
                {s.name.slice(0, 1)}
              </span>
              <p className="dk-store__name">
                <span className="text-muted me-1">{i + 1}</span>
                {s.name}
              </p>
              <p className="dk-store__meta">
                ★ {s.rating.toFixed(1)} · {lang === 'ar' ? 'تم بيع' : 'sold'} {s.sold}
              </p>
              <div className="dk-store__thumbs">
                <span className="dk-skel" style={{ flex: 1, height: 42, borderRadius: 8 }} />
                <span className="dk-skel" style={{ flex: 1, height: 42, borderRadius: 8 }} />
                <span className="dk-skel" style={{ flex: 1, height: 42, borderRadius: 8 }} />
              </div>
            </div>
          ))}
        </div>
      </div>
    </section>
  )
}
