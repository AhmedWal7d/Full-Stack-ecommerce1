import { useEffect } from 'react'
import { Link, NavLink, Outlet, useNavigate } from 'react-router-dom'
import { toast } from 'sonner'
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome'
import type { IconDefinition } from '@fortawesome/fontawesome-svg-core'
import {
  faBox,
  faCircleInfo,
  faEnvelope,
  faFolderOpen,
  faGrip,
  faHouse,
  faImage,
  faPanorama,
  faRightFromBracket,
  faStore,
} from '@fortawesome/free-solid-svg-icons'
import { useAuth } from '../context/AuthContext'
import { useLang } from '../context/LangContext'
import { pathWithLang } from '../routing/langLink'
import { msg } from '../i18n/translations'
import { AdminLangToggle } from './AdminLangToggle'
import { onAdminUnauthorized } from '../api/adminApi'
import { LogoMark } from '../components/brand/Logo'

export function AdminShell() {
  const { lang } = useLang()
  const navigate = useNavigate()
  const { logout, profile } = useAuth()
  const t = msg(lang).admin

  // 401 من أي نقطة إدارية: اخرج لصفحة الدخول برسالة قصيرة بدل «تعذر تحميل البيانات» في كل صفحة.
  useEffect(() => {
    return onAdminUnauthorized(() => {
      logout()
      toast.error(
        lang === 'ar' ? 'انتهت الجلسة، سجّل الدخول من جديد.' : 'Your session ended. Please sign in again.',
      )
      navigate(pathWithLang('/admin/login', lang), { replace: true })
    })
  }, [logout, navigate, lang])

  const onLogout = () => {
    logout()
    navigate(pathWithLang('/admin/login', lang), { replace: true })
  }

  const items: { to: string; label: string; icon: IconDefinition; end?: boolean }[] = [
    { to: '/admin', label: t.navOverview, icon: faHouse, end: true },
    { to: '/admin/products', label: t.navProducts, icon: faBox },
    { to: '/admin/categories', label: t.navCategories, icon: faFolderOpen },
    { to: '/admin/main-slides', label: t.navMainSlides, icon: faPanorama },
    { to: '/admin/category-tiles', label: t.navCategoryTiles, icon: faGrip },
    { to: '/admin/mid-banners', label: t.navMidBanners, icon: faImage },
    { to: '/admin/site-about', label: t.navSiteAbout, icon: faCircleInfo },
    { to: '/admin/contact-messages', label: t.navContactInbox, icon: faEnvelope },
  ]

  const initial = (profile?.email ?? 'A').slice(0, 1).toUpperCase()

  return (
    <div className="admin-page">
      <header className="admin-topbar">
        <div className="admin-topbar__inner">
          <Link to={pathWithLang('/admin', lang)} className="admin-brand">
            <span className="admin-brand__mark">
              <LogoMark size={40} />
            </span>
            <span className="admin-brand__text">
              <strong>دكان</strong>
              <small>{lang === 'ar' ? 'لوحة التحكم' : 'Control panel'}</small>
            </span>
          </Link>

          <div className="admin-topbar__actions">
            <AdminLangToggle />
            <Link to={pathWithLang('/', lang)} className="admin-btn admin-btn--ghost">
              <FontAwesomeIcon icon={faStore} className="fa-fw" />
              <span className="d-none d-sm-inline">{t.backToStore}</span>
            </Link>
            <span className="admin-user" title={profile?.email ?? ''}>
              {initial}
            </span>
            <button type="button" className="admin-icon-btn" onClick={onLogout} aria-label={t.logout}>
              <FontAwesomeIcon icon={faRightFromBracket} />
            </button>
          </div>
        </div>
      </header>

      <div className="admin-body">
        <aside className="admin-side">
          <nav className="admin-nav" aria-label={t.navAria}>
            {items.map((it) => (
              <NavLink
                key={it.to}
                to={pathWithLang(it.to, lang)}
                end={it.end}
                className={({ isActive }) => `admin-nav__link ${isActive ? 'is-active' : ''}`}
              >
                <FontAwesomeIcon icon={it.icon} className="admin-nav__ico" aria-hidden />
                <span>{it.label}</span>
              </NavLink>
            ))}
          </nav>

          <div className="admin-side__foot">
            <p className="admin-side__email">{profile?.email}</p>
            <button type="button" className="admin-side__logout" onClick={onLogout}>
              <FontAwesomeIcon icon={faRightFromBracket} className="fa-fw" />
              {t.logout}
            </button>
          </div>
        </aside>

        <main className="admin-main">
          <Outlet />
        </main>
      </div>
    </div>
  )
}
