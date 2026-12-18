import { useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { toast } from 'sonner'
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome'
import { faArrowLeft, faArrowRight, faEnvelope, faLock } from '@fortawesome/free-solid-svg-icons'
import { AuthApiError } from '../../api/authApi'
import { useAuth } from '../../context/AuthContext'
import { useLang } from '../../context/LangContext'
import { msg } from '../../i18n/translations'
import { pathWithLang } from '../../routing/langLink'
import { AdminLangToggle } from '../../admin/AdminLangToggle'
import { LogoMark } from '../../components/brand/Logo'

const DEFAULT_ADMIN_EMAIL = 'admin@ecommerce.local'
const DEFAULT_ADMIN_PASSWORD = 'ChangeMe123!'

/** تسجيل الدخول عبر `POST` على `authLoginUrl(lang)` (= `{{baseUrl}}/api/auth/login?lang={{lang}}`). */
export function AdminLoginPage() {
  const { lang } = useLang()
  const navigate = useNavigate()
  const { login, logout, isAdmin, token } = useAuth()
  const t = msg(lang).admin

  const [email, setEmail] = useState(DEFAULT_ADMIN_EMAIL)
  const [password, setPassword] = useState(DEFAULT_ADMIN_PASSWORD)
  const [busy, setBusy] = useState(false)

  useEffect(() => {
    if (token && isAdmin) {
      navigate(pathWithLang('/admin', lang), { replace: true })
    }
  }, [token, isAdmin, lang, navigate])

  const onSubmit = async (e: React.FormEvent) => {
    e.preventDefault()
    setBusy(true)
    try {
      const { isAdmin: admin } = await login(email.trim(), password)
      if (!admin) {
        logout()
        toast.error(t.notAdmin)
        setBusy(false)
        return
      }
      toast.success(t.welcome)
      navigate(pathWithLang('/admin', lang), { replace: true })
    } catch (err) {
      const m = err instanceof AuthApiError ? err.message : t.loginFailed
      toast.error(m)
    } finally {
      setBusy(false)
    }
  }

  return (
    <div className="admin-login-page">
      <div className="admin-login-wrap">
        <div className="admin-login-top">
          <Link to={pathWithLang('/', lang)} className="admin-login-brand">
            <span className="admin-login-brand__mark">
              <LogoMark size={40} />
            </span>
            <span className="admin-login-brand__text">
              <strong>دكان</strong>
              <small>{lang === 'ar' ? 'لوحة التحكم' : 'Control panel'}</small>
            </span>
          </Link>
          <AdminLangToggle />
        </div>

        <div className="admin-login-card">
          <div className="admin-login-card__head">
            <h1 className="admin-login-card__title">{t.loginTitle}</h1>
            <p className="admin-login-card__sub">{t.loginSubtitle}</p>
          </div>

          <form onSubmit={onSubmit} className="admin-login-form">
            <div className="admin-field">
              <label className="admin-field__label" htmlFor="adm-email">
                {t.email}
              </label>
              <div className="admin-field__control">
                <FontAwesomeIcon icon={faEnvelope} className="admin-field__icon" />
                <input
                  id="adm-email"
                  type="email"
                  className="admin-field__input"
                  autoComplete="username"
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  required
                />
              </div>
            </div>

            <div className="admin-field">
              <label className="admin-field__label" htmlFor="adm-pw">
                {t.password}
              </label>
              <div className="admin-field__control">
                <FontAwesomeIcon icon={faLock} className="admin-field__icon" />
                <input
                  id="adm-pw"
                  type="password"
                  className="admin-field__input"
                  autoComplete="current-password"
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  required
                />
              </div>
            </div>

            <button type="submit" className="admin-login-submit" disabled={busy}>
              {busy ? t.loading : t.submit}
              {!busy ? (
                <FontAwesomeIcon icon={lang === 'ar' ? faArrowLeft : faArrowRight} className="fa-xs" />
              ) : null}
            </button>
          </form>

          <Link to={pathWithLang('/', lang)} className="admin-login-back">
            {t.backToStore}
          </Link>
        </div>

        <p className="admin-login-foot">
          {lang === 'ar' ? 'دكان · متجر تجريبي' : 'Dakkan · demo store'}
        </p>
      </div>
    </div>
  )
}
