import { useEffect, useState } from 'react'
import { Link, useNavigate, useSearchParams } from 'react-router-dom'
import { toast } from 'sonner'
import { apiConfirmSandboxPayment, apiGetPaymentOrder } from '../api/checkoutApi'
import { CartApiError } from '../api/cartApi'
import { useAuth } from '../context/AuthContext'
import { useCart } from '../context/CartContext'
import { useLang } from '../context/LangContext'
import { msg } from '../i18n/translations'
import { pathWithLang } from '../routing/langLink'
import type { PaymentOrderStatus } from '../types/checkout'

/** أرقام بطاقات الاختبار الرسمية من توثيق Paymob — لا تُخصم أي مبالغ. */
const TEST_CARDS = ['5123456789012346', '5123450000000008', '4111111111111111']

/**
 * صفحة اختبار الدفع. تظهر فقط عندما لا تكون مفاتيح بوابة Paymob مضبوطة على السيرفر،
 * حتى يمكن تجربة مسار الطلب كامل قبل ربط المفاتيح. لا تُرسَل بيانات البطاقة لأي مكان.
 */
export function PaymobSandboxPage() {
  const { lang } = useLang()
  const t = msg(lang).paySandbox
  const { token } = useAuth()
  const { refreshCart } = useCart()
  const navigate = useNavigate()
  const [params] = useSearchParams()
  const reference = params.get('ref') ?? ''
  const [order, setOrder] = useState<PaymentOrderStatus | null>(null)
  const [card, setCard] = useState('')
  const [busy, setBusy] = useState(false)

  useEffect(() => {
    if (!token || !reference) return
    let cancelled = false
    apiGetPaymentOrder(lang, token, reference)
      .then((res) => {
        if (!cancelled) setOrder(res)
      })
      .catch(() => {
        if (!cancelled) setOrder(null)
      })
    return () => {
      cancelled = true
    }
  }, [lang, token, reference])

  const locale = msg(lang).common.numberLocale
  const amount = order ? (order.amountCents / 100).toLocaleString(locale) : ''

  const submit = async () => {
    if (!token || !reference) return
    const digits = card.replace(/\D/g, '')
    if (!TEST_CARDS.includes(digits)) {
      toast.error(t.useTestCard)
      return
    }
    setBusy(true)
    try {
      await apiConfirmSandboxPayment(lang, token, reference)
      await refreshCart()
      navigate(pathWithLang(`/checkout/result?ref=${encodeURIComponent(reference)}`, lang))
    } catch (e) {
      toast.error(e instanceof CartApiError ? e.message : t.error)
      setBusy(false)
    }
  }

  if (order && order.mode && order.mode !== 'sandbox-simulation') {
    return (
      <div className="container-fluid raya-container py-5">
        <div className="alert alert-info">{t.notSandbox}</div>
        <Link to={pathWithLang('/cart', lang)} className="btn btn-primary">
          {t.backCart}
        </Link>
      </div>
    )
  }

  return (
    <div className="container-fluid raya-container py-5">
      <div className="row justify-content-center">
        <div className="col-12 col-md-8 col-lg-6">
          <div className="alert alert-warning small mb-3">
            <strong>{t.bannerTitle}</strong>
            <div className="mt-1">{t.bannerBody}</div>
          </div>
          <div className="card border-0 shadow-sm">
            <div className="card-body p-4">
              <h1 className="h6 fw-bold text-dark mb-3">{t.title}</h1>
              {order ? (
                <p className="small text-secondary mb-3">
                  {t.orderLabel}: <span dir="ltr">{order.reference}</span>
                  {' — '}
                  {t.amountLabel}: <strong className="text-dark">{amount} {order.currency}</strong>
                </p>
              ) : null}
              <label className="form-label small text-secondary" htmlFor="sandbox-card">
                {t.cardLabel}
              </label>
              <input
                id="sandbox-card"
                className="form-control mb-2"
                dir="ltr"
                inputMode="numeric"
                autoComplete="off"
                placeholder="5123 4567 8901 2346"
                value={card}
                onChange={(e) => setCard(e.target.value)}
              />
              <p className="small text-muted mb-3">{t.cardHint}</p>
              <button
                type="button"
                className="btn btn-primary w-100 fw-semibold py-2"
                disabled={busy || !reference}
                onClick={() => void submit()}
              >
                {busy ? t.paying : t.pay}
              </button>
              <p className="small text-muted mt-3 mb-0">{t.noCharge}</p>
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}
