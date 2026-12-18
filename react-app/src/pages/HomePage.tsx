import { useEffect, useMemo, useState } from 'react'
import { useLang } from '../context/LangContext'
import { useHomeData } from '../hooks/useHomeData'
import { fetchWebProducts } from '../api/fetchCatalog'
import { HeroShop } from '../components/home/HeroShop'
import { CategoryShowcase } from '../components/home/CategoryShowcase'
import { ProductRail } from '../components/home/ProductRail'
import { PromoBanners } from '../components/home/PromoBanners'
import { StoreStrip } from '../components/home/StoreStrip'
import { TrustBar } from '../components/home/TrustBar'
import type { HomeProduct } from '../types/home'
import { msg } from '../i18n/translations'

export function HomePage() {
  const { lang } = useLang()
  const { data, loading, error } = useHomeData(lang)
  const [all, setAll] = useState<HomeProduct[]>([])

  useEffect(() => {
    let cancelled = false
    fetchWebProducts(lang)
      .then((list) => {
        if (!cancelled) setAll(list)
      })
      .catch(() => {
        if (!cancelled) setAll([])
      })
    return () => {
      cancelled = true
    }
  }, [lang])

  const counts = useMemo(() => {
    const map: Record<string, number> = {}
    for (const p of all) {
      if (!p.categoryId) continue
      map[String(p.categoryId)] = (map[String(p.categoryId)] ?? 0) + 1
    }
    return map
  }, [all])

  const deals = useMemo(
    () =>
      [...all]
        .filter((p) => p.originalPrice > p.currentPrice)
        .sort((a, b) => discountOf(b) - discountOf(a))
        .slice(0, 10),
    [all],
  )

  const fresh = useMemo(() => [...all].slice(-10).reverse(), [all])

  if (error) {
    return (
      <div className="dk-shell py-5">
        <div className="alert alert-danger mb-0" role="alert">
          {error}
        </div>
      </div>
    )
  }

  if (loading || !data) {
    return (
      <div className="dk-page">
        <div className="dk-shell" style={{ paddingBlock: '2rem' }}>
          <div className="dk-skel" style={{ height: 360, borderRadius: 26 }} />
          <div className="d-flex gap-3 mt-4">
            {[0, 1, 2, 3, 4].map((i) => (
              <div key={i} className="dk-skel" style={{ width: 200, height: 260 }} />
            ))}
          </div>
          <span className="visually-hidden">{msg(lang).home.loadingAria}</span>
        </div>
      </div>
    )
  }

  const catCounts: Record<string, number> = {}
  for (const item of data.categorySlider) {
    if (!item.slug) continue
    const cat = all.find((p) => p.categoryTitleAr === item.titleAr)
    if (cat?.categoryId) catCounts[item.slug] = counts[String(cat.categoryId)] ?? 0
  }

  return (
    <div className="dk-page">
      <HeroShop slides={data.mainSlider} lang={lang} />
      <CategoryShowcase items={data.categorySlider} counts={catCounts} lang={lang} />

      <ProductRail
        title={lang === 'ar' ? 'عروض لفترة محدودة' : 'Limited-time deals'}
        kicker={lang === 'ar' ? 'وفّر أكثر' : 'Save more'}
        ctaLabel={lang === 'ar' ? 'كل العروض' : 'All deals'}
        ctaHref="/c/offers"
        products={deals}
        lang={lang}
        countdown
      />

      <StoreStrip lang={lang} />

      <PromoBanners banners={data.midBanners} lang={lang} />

      <ProductRail
        title={data.chosenForYou.sectionTitleAr ? pick(data.chosenForYou.sectionTitleAr, data.chosenForYou.sectionTitleEn, lang) : 'اخترنا لك'}
        kicker={lang === 'ar' ? 'مختارة بعناية' : 'Handpicked'}
        ctaLabel={lang === 'ar' ? 'عرض الكل' : 'View all'}
        ctaHref={data.chosenForYou.ctaHref}
        products={data.chosenForYou.products}
        lang={lang}
      />

      <ProductRail
        title={lang === 'ar' ? 'وصل حديثاً' : 'New arrivals'}
        kicker={lang === 'ar' ? 'جديد دكان' : 'Just landed'}
        ctaLabel={lang === 'ar' ? 'عرض الكل' : 'View all'}
        ctaHref="/c/offers"
        products={fresh}
        lang={lang}
      />

      <ProductRail
        title={pick(data.bestOffers.sectionTitleAr, data.bestOffers.sectionTitleEn, lang)}
        kicker={lang === 'ar' ? 'أفضل سعر' : 'Best price'}
        ctaLabel={lang === 'ar' ? 'عرض الكل' : 'View all'}
        ctaHref={data.bestOffers.ctaHref}
        products={data.bestOffers.products}
        lang={lang}
      />

      <ProductRail
        title={pick(data.mostWanted.sectionTitleAr, data.mostWanted.sectionTitleEn, lang)}
        kicker={lang === 'ar' ? 'الأكثر طلباً' : 'Trending'}
        ctaLabel={lang === 'ar' ? 'عرض الكل' : 'View all'}
        ctaHref={data.mostWanted.ctaHref}
        products={data.mostWanted.products}
        lang={lang}
      />

      <TrustBar lang={lang} />
    </div>
  )
}

function discountOf(p: HomeProduct) {
  if (p.originalPrice <= 0) return 0
  return (p.originalPrice - p.currentPrice) / p.originalPrice
}

function pick(ar: string, en: string, lang: 'ar' | 'en') {
  return lang === 'ar' ? ar || en : en || ar
}
