import { useCallback, useEffect, useMemo, useRef, useState } from 'react'
import { useLocation, useNavigate } from 'react-router-dom'
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome'
import { faMagnifyingGlass, faXmark } from '@fortawesome/free-solid-svg-icons'
import type { HomeProduct, Lang } from '../../types/home'
import type { WebStoreCategory } from '../../types/catalog'
import { fetchWebCategories, fetchWebSearch, WEB_SEARCH_MIN_CHARS } from '../../api/fetchCatalog'
import { localized } from '../../utils/localized'
import { pathWithLang } from '../../routing/langLink'
import { msg } from '../../i18n/translations'

type Props = {
  lang: Lang
  className?: string
  placeholder?: string
}

const RETURN_KEY = 'dk-search-return'
const DEBOUNCE_MS = 220

type Suggestion =
  | { kind: 'category'; id: number; label: string; to: string }
  | { kind: 'product'; id: number; label: string; to: string; image: string; price: string }

/** مربع البحث في الهيدر: اقتراحات لحظية للمنتجات والتصنيفات + تشغيل البحث بـ Enter. */
export function SearchBox({ lang, className, placeholder }: Props) {
  const navigate = useNavigate()
  const { pathname, search } = useLocation()
  const [term, setTerm] = useState('')
  const [open, setOpen] = useState(false)
  const [active, setActive] = useState(-1)
  const [products, setProducts] = useState<HomeProduct[]>([])
  const [cats, setCats] = useState<WebStoreCategory[]>([])
  const [busy, setBusy] = useState(false)
  const wrapRef = useRef<HTMLDivElement | null>(null)
  const inputRef = useRef<HTMLInputElement | null>(null)
  const seqRef = useRef(0)

  const onSearchPage = pathname.endsWith('/search')

  // Keep the box in sync with ?q= on the results page.
  useEffect(() => {
    if (!onSearchPage) return
    const q = new URLSearchParams(search).get('q')
    if (q) setTerm(q)
  }, [onSearchPage, search])

  // Load categories once for the category suggestions.
  useEffect(() => {
    let cancelled = false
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

  // Debounced product suggestions.
  useEffect(() => {
    const q = term.trim()
    if (q.length < WEB_SEARCH_MIN_CHARS) {
      setProducts([])
      setBusy(false)
      return undefined
    }
    const controller = new AbortController()
    const seq = ++seqRef.current
    setBusy(true)
    const id = window.setTimeout(() => {
      fetchWebSearch(lang, q, 5, controller.signal)
        .then((list) => {
          if (seq !== seqRef.current) return
          setProducts(list.slice(0, 5))
        })
        .catch(() => {
          if (seq !== seqRef.current) return
          setProducts([])
        })
        .finally(() => {
          if (seq === seqRef.current) setBusy(false)
        })
    }, DEBOUNCE_MS)
    return () => {
      window.clearTimeout(id)
      controller.abort()
    }
  }, [term, lang])

  useEffect(() => {
    if (!open) return
    const onDown = (e: MouseEvent) => {
      if (wrapRef.current && !wrapRef.current.contains(e.target as Node)) setOpen(false)
    }
    document.addEventListener('mousedown', onDown)
    return () => document.removeEventListener('mousedown', onDown)
  }, [open])

  const suggestions = useMemo<Suggestion[]>(() => {
    const q = term.trim().toLowerCase()
    const catHits: Suggestion[] =
      q.length < WEB_SEARCH_MIN_CHARS
        ? []
        : cats
            .filter((c) => {
              const ar = c.titleAr.toLowerCase()
              const en = c.titleEn.toLowerCase()
              return ar.includes(q) || en.includes(q) || ar.includes(q.replace('أ', 'ا'))
            })
            .slice(0, 3)
            .map((c) => ({
              kind: 'category' as const,
              id: c.id,
              label: localized(c.titleAr, c.titleEn, lang),
              to: pathWithLang(`/c/${c.slug}`, lang),
            }))

    const productHits: Suggestion[] = products.map((p) => ({
      kind: 'product' as const,
      id: p.id,
      label: localized(p.titleAr, p.titleEn, lang),
      to: pathWithLang(p.productHref, lang),
      image: p.imageUrl,
      price: `${p.currentPrice.toLocaleString(msg(lang).common.numberLocale)} ${localized(p.currencyAr, p.currencyEn, lang)}`,
    }))

    return [...catHits, ...productHits]
  }, [term, cats, products, lang])

  const runSearch = useCallback(
    (raw?: string) => {
      const q = (raw ?? term).trim()
      if (q.length < WEB_SEARCH_MIN_CHARS) return
      if (!onSearchPage) {
        try {
          sessionStorage.setItem(RETURN_KEY, pathname + search)
        } catch {
          /* ignore */
        }
      }
      setOpen(false)
      setActive(-1)
      inputRef.current?.blur()
      navigate(pathWithLang(`/search?q=${encodeURIComponent(q)}`, lang))
    },
    [term, onSearchPage, pathname, search, navigate, lang],
  )

  const goTo = useCallback(
    (s: Suggestion) => {
      setOpen(false)
      setActive(-1)
      navigate(s.to)
    },
    [navigate],
  )

  /** مسح الكلمة يرجّع الصفحة اللي كان عليها قبل البحث. */
  const clear = useCallback(() => {
    setTerm('')
    setProducts([])
    setOpen(false)
    setActive(-1)
    if (!onSearchPage) return
    let back = '/'
    try {
      back = sessionStorage.getItem(RETURN_KEY) || '/'
    } catch {
      back = '/'
    }
    navigate(back.startsWith('/') ? back : '/')
  }, [onSearchPage, navigate])

  const onKeyDown = (e: React.KeyboardEvent<HTMLInputElement>) => {
    if (e.key === 'ArrowDown') {
      e.preventDefault()
      if (!open) setOpen(true)
      setActive((i) => Math.min(i + 1, suggestions.length - 1))
      return
    }
    if (e.key === 'ArrowUp') {
      e.preventDefault()
      setActive((i) => Math.max(i - 1, -1))
      return
    }
    if (e.key === 'Escape') {
      setOpen(false)
      setActive(-1)
      return
    }
    if (e.key === 'Enter') {
      e.preventDefault()
      if (open && active >= 0 && suggestions[active]) {
        goTo(suggestions[active])
      } else {
        runSearch()
      }
    }
  }

  const showPanel = open && term.trim().length >= WEB_SEARCH_MIN_CHARS

  return (
    <div className={`dk-search-wrap ${className ?? ''}`} ref={wrapRef}>
      <form
        className="dk-search"
        role="search"
        onSubmit={(e) => {
          e.preventDefault()
          runSearch()
        }}
      >
        <FontAwesomeIcon icon={faMagnifyingGlass} className="dk-search__icon" />
        <input
          ref={inputRef}
          type="search"
          value={term}
          autoComplete="off"
          onChange={(e) => {
            setTerm(e.target.value)
            setOpen(true)
            setActive(-1)
          }}
          onFocus={() => setOpen(true)}
          onKeyDown={onKeyDown}
          placeholder={placeholder ?? (lang === 'ar' ? 'دوّر على منتج، ماركة، أو تصنيف…' : 'Search products, brands, categories…')}
          aria-label={lang === 'ar' ? 'بحث' : 'Search'}
          aria-autocomplete="list"
          aria-expanded={showPanel}
        />
        {term.length > 0 ? (
          <button type="button" className="dk-search__clear" onClick={clear} aria-label={lang === 'ar' ? 'مسح البحث' : 'Clear search'}>
            <FontAwesomeIcon icon={faXmark} className="fa-xs" />
          </button>
        ) : null}
      </form>

      {showPanel ? (
        <div className="dk-suggest" role="listbox">
          {busy && suggestions.length === 0 ? (
            <div className="dk-suggest__empty">{lang === 'ar' ? 'بندوّر…' : 'Searching…'}</div>
          ) : null}

          {suggestions.length > 0 ? (
            <ul className="dk-suggest__list">
              {suggestions.map((s, i) => (
                <li key={`${s.kind}-${s.id}`}>
                  <button
                    type="button"
                    role="option"
                    aria-selected={i === active}
                    className={`dk-suggest__item ${i === active ? 'is-active' : ''}`}
                    onMouseEnter={() => setActive(i)}
                    onClick={() => goTo(s)}
                  >
                    {s.kind === 'category' ? (
                      <>
                        <span className="dk-suggest__icon">
                          <FontAwesomeIcon icon={faMagnifyingGlass} className="fa-xs" />
                        </span>
                        <span className="dk-suggest__text">
                          <span className="dk-suggest__title">{s.label}</span>
                          <span className="dk-suggest__meta">{lang === 'ar' ? 'تصنيف' : 'Category'}</span>
                        </span>
                      </>
                    ) : (
                      <>
                        <img className="dk-suggest__thumb" src={s.image} alt="" loading="lazy" />
                        <span className="dk-suggest__text">
                          <span className="dk-suggest__title">{s.label}</span>
                          <span className="dk-suggest__meta">{s.price}</span>
                        </span>
                      </>
                    )}
                  </button>
                </li>
              ))}
            </ul>
          ) : null}

          {!busy && suggestions.length === 0 ? (
            <div className="dk-suggest__empty">
              {lang === 'ar' ? 'مفيش اقتراحات — اضغط Enter للبحث الكامل' : 'No suggestions — press Enter to search'}
            </div>
          ) : null}

          <button type="button" className="dk-suggest__all" onClick={() => runSearch()}>
            {lang === 'ar' ? `اعرض كل نتائج «${term.trim()}»` : `See all results for “${term.trim()}”`}
          </button>
        </div>
      ) : null}
    </div>
  )
}
