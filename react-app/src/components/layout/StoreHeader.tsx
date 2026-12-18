import { useCallback, useEffect, useMemo, useRef, useState } from 'react'
import { NavLink, useLocation, useNavigate } from 'react-router-dom'
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome'
import {
  faBars,
  faCartShopping,
  faChevronDown,
  faGlobe,
  faHeart,
  faMagnifyingGlass,
  faUser,
  faXmark,
} from '@fortawesome/free-solid-svg-icons'
import { useLang } from '../../context/LangContext'
import { useAuth } from '../../context/AuthContext'
import { useCart } from '../../context/CartContext'
import { useFavorites } from '../../context/FavoritesContext'
import { navStrings } from '../../i18n/nav'
import { localized } from '../../utils/localized'
import { pathWithLang } from '../../routing/langLink'
import { msg } from '../../i18n/translations'
import { fetchWebCategories } from '../../api/fetchCatalog'
import type { WebStoreCategory } from '../../types/catalog'
import { Logo } from '../brand/Logo'

export function StoreHeader() {
  const { lang, setLang } = useLang()
  const navigate = useNavigate()
  const { pathname, search } = useLocation()
  const { isAuthenticated, logout } = useAuth()
  const { itemCount } = useCart()
  const { itemCount: favCount } = useFavorites()
  const nav = navStrings(lang)
  const otherLang = lang === 'ar' ? 'en' : 'ar'

  const [drawerOpen, setDrawerOpen] = useState(false)
  const [stuck, setStuck] = useState(false)
  const [catOpen, setCatOpen] = useState(false)
  const [cats, setCats] = useState<WebStoreCategory[]>([])
  const [term, setTerm] = useState('')

  useEffect(() => {
    if (!pathname.endsWith('/search')) return
    const q = new URLSearchParams(search).get('q')
    if (q) setTerm(q)
  }, [pathname, search])
  const catRef = useRef<HTMLDivElement | null>(null)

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

  useEffect(() => {
    const onScroll = () => setStuck(window.scrollY > 40)
    onScroll()
    window.addEventListener('scroll', onScroll, { passive: true })
    return () => window.removeEventListener('scroll', onScroll)
  }, [])

  useEffect(() => {
    if (!catOpen) return
    const onDown = (e: MouseEvent) => {
      if (catRef.current && !catRef.current.contains(e.target as Node)) setCatOpen(false)
    }
    const onKey = (e: KeyboardEvent) => {
      if (e.key === 'Escape') setCatOpen(false)
    }
    document.addEventListener('mousedown', onDown)
    document.addEventListener('keydown', onKey)
    return () => {
      document.removeEventListener('mousedown', onDown)
      document.removeEventListener('keydown', onKey)
    }
  }, [catOpen])

  useEffect(() => {
    document.body.style.overflow = drawerOpen ? 'hidden' : ''
    return () => {
      document.body.style.overflow = ''
    }
  }, [drawerOpen])

  const submitSearch = useCallback(
    (e: React.FormEvent) => {
      e.preventDefault()
      const q = term.trim()
      if (q.length < 2) return
      navigate(pathWithLang(`/search?q=${encodeURIComponent(q)}`, lang))
      setDrawerOpen(false)
    },
    [term, navigate, lang],
  )

  const onLogout = useCallback(() => {
    logout()
    setDrawerOpen(false)
    navigate(pathWithLang('/', lang), { replace: true })
  }, [logout, lang, navigate])

  const inlineCats = useMemo(() => cats.slice(0, 6), [cats])

  return (
    <>
      <header className={`dk-header ${stuck ? 'is-stuck' : ''}`}>
        <div className="dk-announce d-none d-sm-block">
          <div className="dk-shell dk-announce__inner">
            <span className="dk-announce__item">
              <span className="dk-announce__dot" />
              شحن مجاني للطلبات فوق ٥٠٠ ج.م
            </span>
            <span className="dk-announce__item d-none d-md-inline-flex">
              <span className="dk-announce__dot" />
              إرجاع مجاني خلال ١٤ يوم
            </span>
            <span className="dk-announce__item d-none d-lg-inline-flex">
              <span className="dk-announce__dot" />
              الدفع عند الاستلام متاح في كل المحافظات
            </span>
          </div>
        </div>

        <div className="dk-shell dk-header__main">
          <button
            type="button"
            className="dk-icon-btn d-lg-none"
            aria-label={nav.menuAria}
            onClick={() => setDrawerOpen(true)}
          >
            <FontAwesomeIcon icon={faBars} />
          </button>

          <NavLink to={pathWithLang('/', lang)} className="dk-logo" end aria-label="دكان">
            <Logo />
          </NavLink>

          <form className="dk-search d-none d-md-block" onSubmit={submitSearch} role="search">
            <FontAwesomeIcon icon={faMagnifyingGlass} className="dk-search__icon" />
            <input
              type="search"
              value={term}
              onChange={(e) => setTerm(e.target.value)}
              placeholder={lang === 'ar' ? 'دوّر على منتج، ماركة، أو تصنيف…' : 'Search products, brands, categories…'}
              aria-label={lang === 'ar' ? 'بحث' : 'Search'}
            />
          </form>

          <div className="dk-actions">
            <button
              type="button"
              className="dk-icon-btn d-none d-sm-grid"
              onClick={() => setLang(otherLang)}
              aria-label={nav.otherLang}
            >
              <FontAwesomeIcon icon={faGlobe} />
            </button>
            <button
              type="button"
              className="dk-icon-btn d-sm-none"
              onClick={() => setLang(otherLang)}
              aria-label={nav.otherLang}
            >
              <FontAwesomeIcon icon={faGlobe} />
            </button>

            <NavLink
              to={pathWithLang(isAuthenticated ? '/account' : '/login', lang)}
              className="dk-icon-btn d-none d-sm-grid"
              aria-label={isAuthenticated ? nav.accountAria : nav.login}
            >
              <FontAwesomeIcon icon={faUser} />
            </NavLink>

            <NavLink
              to={pathWithLang(isAuthenticated ? '/wishlist' : '/login', lang)}
              className="dk-icon-btn"
              aria-label={nav.wishlistAria}
            >
              <FontAwesomeIcon icon={faHeart} />
              {isAuthenticated && favCount > 0 ? (
                <span className="dk-icon-btn__badge">{favCount > 99 ? '99+' : favCount}</span>
              ) : null}
            </NavLink>

            <NavLink
              to={pathWithLang('/cart', lang)}
              className="dk-icon-btn"
              aria-label={nav.cartAria}
            >
              <FontAwesomeIcon icon={faCartShopping} />
              {isAuthenticated && itemCount > 0 ? (
                <span className="dk-icon-btn__badge">{itemCount > 99 ? '99+' : itemCount}</span>
              ) : null}
            </NavLink>

            <NavLink
              to={pathWithLang(isAuthenticated ? '/account' : '/login', lang)}
              className="dk-account-link d-none d-xl-inline"
            >
              {isAuthenticated ? nav.accountAria : nav.login}
            </NavLink>
          </div>
        </div>

        <div className="dk-navrow d-none d-lg-block">
          <div className="dk-shell dk-navrow__inner">
            <NavLink to={pathWithLang('/', lang)} end className="dk-navlink">
              الرئيسية
            </NavLink>

            <div className="position-relative" ref={catRef}>
              <button
                type="button"
                className={`dk-navlink border-0 bg-transparent ${catOpen ? 'is-active' : ''}`}
                aria-expanded={catOpen}
                aria-haspopup="true"
                onClick={() => setCatOpen((o) => !o)}
              >
                التصنيفات
                <FontAwesomeIcon icon={faChevronDown} className="fa-xs" />
              </button>
              {catOpen ? (
                <div className="dk-cat-menu" role="menu">
                  {cats.map((c) => (
                    <NavLink
                      key={c.id}
                      to={pathWithLang(`/c/${c.slug}`, lang)}
                      className="dk-cat-menu__item"
                      onClick={() => setCatOpen(false)}
                      role="menuitem"
                    >
                      <span>{localized(c.titleAr, c.titleEn, lang)}</span>
                    </NavLink>
                  ))}
                  {cats.length === 0 ? (
                    <span className="dk-cat-menu__item text-muted">—</span>
                  ) : null}
                </div>
              ) : null}
            </div>

            {inlineCats.slice(1, 6).map((c) => (
              <NavLink
                key={c.id}
                to={pathWithLang(`/c/${c.slug}`, lang)}
                className={({ isActive }) => `dk-navlink ${isActive ? 'is-active' : ''}`}
              >
                {localized(c.titleAr, c.titleEn, lang)}
              </NavLink>
            ))}

            <NavLink
              to={pathWithLang('/c/offers', lang)}
              className={({ isActive }) =>
                `dk-navlink dk-navlink--accent ${isActive ? 'is-active' : ''}`
              }
            >
              العروض
            </NavLink>

            <NavLink to={pathWithLang('/about', lang)} className="dk-navlink">
              {nav.aboutUs}
            </NavLink>
            <NavLink to={pathWithLang('/contact', lang)} className="dk-navlink">
              {nav.contactUs}
            </NavLink>

            <span className="dk-nav__spacer" />
            <span className="dk-nav__meta d-none d-xl-inline-flex">
              <FontAwesomeIcon icon={faCartShopping} className="fa-xs" />
              توصيل خلال ٢–٤ أيام عمل
            </span>
          </div>
        </div>

        <div className="dk-shell d-md-none pb-2">
          <form className="dk-search" onSubmit={submitSearch} role="search">
            <FontAwesomeIcon icon={faMagnifyingGlass} className="dk-search__icon" />
            <input
              type="search"
              value={term}
              onChange={(e) => setTerm(e.target.value)}
              placeholder={lang === 'ar' ? 'دوّر على منتج…' : 'Search…'}
              aria-label={lang === 'ar' ? 'بحث' : 'Search'}
            />
          </form>
        </div>
      </header>

      <div
        className={`dk-drawer-backdrop ${drawerOpen ? 'is-open' : ''}`}
        onClick={() => setDrawerOpen(false)}
        aria-hidden={!drawerOpen}
      />
      <aside
        className={`dk-drawer ${drawerOpen ? 'is-open' : ''}`}
        role="dialog"
        aria-modal="true"
        aria-label={nav.categoriesTitle}
        style={{ visibility: drawerOpen ? 'visible' : 'hidden' }}
      >
        <div className="dk-drawer__head">
          <span>دكان</span>
          <button
            type="button"
            className="dk-icon-btn"
            onClick={() => setDrawerOpen(false)}
            aria-label={msg(lang).a11y.closeDrawer}
          >
            <FontAwesomeIcon icon={faXmark} />
          </button>
        </div>
        <div className="flex-grow-1 overflow-y-auto">
          <NavLink to={pathWithLang('/', lang)} className="dk-drawer__link" onClick={() => setDrawerOpen(false)} end>
            الرئيسية
          </NavLink>
          {cats.map((c) => (
            <NavLink
              key={c.id}
              to={pathWithLang(`/c/${c.slug}`, lang)}
              className="dk-drawer__link"
              onClick={() => setDrawerOpen(false)}
            >
              {localized(c.titleAr, c.titleEn, lang)}
            </NavLink>
          ))}
          <NavLink to={pathWithLang('/about', lang)} className="dk-drawer__link" onClick={() => setDrawerOpen(false)}>
            {nav.aboutUs}
          </NavLink>
          <NavLink to={pathWithLang('/contact', lang)} className="dk-drawer__link" onClick={() => setDrawerOpen(false)}>
            {nav.contactUs}
          </NavLink>
          <NavLink
            to={pathWithLang(isAuthenticated ? '/account' : '/login', lang)}
            className="dk-drawer__link"
            onClick={() => setDrawerOpen(false)}
          >
            {isAuthenticated ? nav.accountAria : nav.login}
          </NavLink>
          {!isAuthenticated ? (
            <NavLink to={pathWithLang('/register', lang)} className="dk-drawer__link" onClick={() => setDrawerOpen(false)}>
              {nav.register}
            </NavLink>
          ) : (
            <button type="button" className="dk-drawer__link btn btn-link w-100 text-start border-0" onClick={onLogout}>
              {nav.logout}
            </button>
          )}
        </div>
      </aside>
    </>
  )
}
