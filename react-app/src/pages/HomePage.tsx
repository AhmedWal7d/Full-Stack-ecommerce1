import { useEffect, useMemo, useState } from 'react'
import { useLang } from '../context/LangContext'
import { useHomeData } from '../hooks/useHomeData'
import { fetchWebCategories, fetchWebProducts } from '../api/fetchCatalog'
import { HeroShop } from '../components/home/HeroShop'
import { CategoryShowcase } from '../components/home/CategoryShowcase'
import { ProductRail } from '../components/home/ProductRail'
import { PromoBanners } from '../components/home/PromoBanners'
import { StoryBand } from '../components/home/StoryBand'
import { TrustBar } from '../components/home/TrustBar'
import { Reveal } from '../components/home/Reveal'
import type { HomeProduct } from '../types/home'
import type { WebStoreCategory } from '../types/catalog'
import { msg } from '../i18n/translations'
import { localized } from '../utils/localized'

export function HomePage() {
  const { lang } = useLang()
  const { data, loading, error } = useHomeData(lang)
  const [all, setAll] = useState<HomeProduct[]>([])
  const [cats, setCats] = useState<WebStoreCategory[]>([])

  useEffect(() => {
    let cancelled = false
    fetchWebProducts(lang)
      .then((list) => {
        if (!cancelled) setAll(list)
      })
      .catch(() => {
        if (!cancelled) setAll([])
      })
    fetchWebCategories(lang)
      .then((list) => {
        if (!cancelled) setCats(list)
      })
      .catch(() => {
        if (!cancelled) setCats([])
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

  /** شريطان لتصنيفين حقيقيين من الكتالوج — يعرضان منتجات فعلية بدل تكرار نفس الأشرطة. */
  const categoryRails = useMemo(() => {
    const byCat = new Map<number, HomeProduct[]>()
    for (const p of all) {
      if (!p.categoryId) continue
      const list = byCat.get(p.categoryId) ?? []
      list.push(p)
      byCat.set(p.categoryId, list)
    }
    return cats
      .filter((c) => c.slug !== 'offers')
      .map((c) => ({ cat: c, items: byCat.get(c.id) ?? [] }))
      .filter((r) => r.items.length >= 6)
      .sort((a, b) => b.items.length - a.items.length)
      .slice(0, 2)
      .map((r) => ({
        cat: r.cat,
        items: [...r.items].sort((a, b) => b.rating - a.rating).slice(0, 10),
      }))
  }, [all, cats])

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

  const storyImages = [
    data.chosenForYou.products[0]?.imageUrl,
    data.bestOffers.products[0]?.imageUrl ?? all[1]?.imageUrl,
  ].filter(Boolean) as string[]

  return (
    <div className="dk-page">
      <HeroShop slides={data.mainSlider} lang={lang} />

      <Reveal>
        <CategoryShowcase items={data.categorySlider} counts={catCounts} lang={lang} />
      </Reveal>

      <Reveal>
        <ProductRail
          title={lang === 'ar' ? 'عروض لفترة محدودة' : 'Limited-time deals'}
          kicker={lang === 'ar' ? 'وفّر أكثر' : 'Save more'}
          ctaLabel={lang === 'ar' ? 'كل العروض' : 'All deals'}
          ctaHref="/c/offers"
          products={deals}
          lang={lang}
          countdown
        />
      </Reveal>

      <Reveal>
        <StoryBand lang={lang} images={storyImages} />
      </Reveal>

      <Reveal>
        <PromoBanners banners={data.midBanners} lang={lang} />
      </Reveal>

      {categoryRails[0] ? (
        <Reveal>
          <ProductRail
            title={`${lang === 'ar' ? 'الأفضل في' : 'Best in'} ${localized(
              categoryRails[0].cat.titleAr,
              categoryRails[0].cat.titleEn,
              lang,
            )}`}
            kicker={lang === 'ar' ? 'الأعلى تقييماً' : 'Top rated'}
            ctaLabel={lang === 'ar' ? 'عرض الكل' : 'View all'}
            ctaHref={`/c/${categoryRails[0].cat.slug}`}
            products={categoryRails[0].items}
            lang={lang}
          />
        </Reveal>
      ) : null}

      <Reveal>
        <ProductRail
          title={localized(data.chosenForYou.sectionTitleAr, data.chosenForYou.sectionTitleEn, lang) || 'اخترنا لك'}
          kicker={lang === 'ar' ? 'مختارة بعناية' : 'Handpicked'}
          ctaLabel={lang === 'ar' ? 'عرض الكل' : 'View all'}
          ctaHref={data.chosenForYou.ctaHref}
          products={data.chosenForYou.products}
          lang={lang}
        />
      </Reveal>

      {categoryRails[1] ? (
        <Reveal>
          <ProductRail
            title={`${lang === 'ar' ? 'الأفضل في' : 'Best in'} ${localized(
              categoryRails[1].cat.titleAr,
              categoryRails[1].cat.titleEn,
              lang,
            )}`}
            kicker={lang === 'ar' ? 'الأعلى تقييماً' : 'Top rated'}
            ctaLabel={lang === 'ar' ? 'عرض الكل' : 'View all'}
            ctaHref={`/c/${categoryRails[1].cat.slug}`}
            products={categoryRails[1].items}
            lang={lang}
          />
        </Reveal>
      ) : null}

      <Reveal>
        <ProductRail
          title={lang === 'ar' ? 'وصل حديثاً' : 'New arrivals'}
          kicker={lang === 'ar' ? 'جديد دكان' : 'Just landed'}
          ctaLabel={lang === 'ar' ? 'عرض الكل' : 'View all'}
          ctaHref="/c/offers"
          products={fresh}
          lang={lang}
        />
      </Reveal>

      <Reveal>
        <ProductRail
          title={localized(data.bestOffers.sectionTitleAr, data.bestOffers.sectionTitleEn, lang) || 'أفضل العروض'}
          kicker={lang === 'ar' ? 'أفضل سعر' : 'Best price'}
          ctaLabel={lang === 'ar' ? 'عرض الكل' : 'View all'}
          ctaHref={data.bestOffers.ctaHref}
          products={data.bestOffers.products}
          lang={lang}
        />
      </Reveal>

      <Reveal>
        <ProductRail
          title={localized(data.mostWanted.sectionTitleAr, data.mostWanted.sectionTitleEn, lang) || 'الأكثر طلباً'}
          kicker={lang === 'ar' ? 'الأكثر طلباً' : 'Trending'}
          ctaLabel={lang === 'ar' ? 'عرض الكل' : 'View all'}
          ctaHref={data.mostWanted.ctaHref}
          products={data.mostWanted.products}
          lang={lang}
        />
      </Reveal>

      <Reveal>
        <TrustBar lang={lang} />
      </Reveal>
    </div>
  )
}

function discountOf(p: HomeProduct) {
  if (p.originalPrice <= 0) return 0
  return (p.originalPrice - p.currentPrice) / p.originalPrice
}
