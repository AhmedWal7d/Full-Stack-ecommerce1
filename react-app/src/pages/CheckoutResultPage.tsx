import { useEffect, useRef, useState } from 'react'
import { Link, useSearchParams } from 'react-router-dom'
import { apiConfirmPaymobReturn, apiGetPaymentOrder } from '../api/checkoutApi'
import { CartApiError } from '../api/cartApi'
import { useAuth } from '../context/AuthContext'
import { useLang } from '../context/LangContext'
import { msg } from '../i18n/translations'
import { pathWithLang } from '../routing/langLink'
import type { PaymentOrderStatus } from '../types/checkout'

/**
 * الصفحة التي تعود إليها البوابة بعد الدفع. حالة الطلب تُقرأ من السيرفر فقط
 * (يحدّثها callback البوابة الموقّع)، وليس من معاملات الرابط.
 */
export function CheckoutResultPage() {
  const { lang } = useLang()
  const t = msg(lang).checkoutResult
  const { token } = useAuth()
  const [params] = useSearchParams()
  const reference = params.get('ref') ?? ''
  const [order, setOrder] = useState<PaymentOrderStatus | null>(null)
  const [error, setError] = useState<string | null>(null)
  const tries = useRef(0)

  useEffect(() => {
    if (!token || !reference) return
    let cancelled = false
    let timer: number | undefined
    const verifyOnce = async () => {
      const hmac = params.get('hmac')
      const txId = params.get('id')
      if (!hmac || !txId) return
      const payload: Record<string, string> = {}
      params.forEach((value, key) => {
        payload[key] = value
      })
      try {
        await apiConfirmPaymobReturn(lang, token, reference, payload)
      } catch {
        // التوقيع مش سليم أو الطلب مش بتاعه — نسيب الحالة زي ما هي، السيرفر هو المرجع
      }
    }
    const load = async () => {
      try {
        const res = await apiGetPaymentOrder(lang, token, reference)
        if (cancelled) return
        setOrder(res)
        setError(null)
        if (res.status === 'pending' && tries.current < 8) {
          tries.current += 1
          timer = window.setTimeout(() => void load(), 2500)
        }
      } catch (e) {
        if (cancelled) return
        setError(e instanceof CartApiError ? e.message : t.error)
      }
    }
    void verifyOnce().then(() => load())
    return () => {
      cancelled = true
      if (timer) window.clearTimeout(timer)
    }
  }, [lang, token, reference, t.error, params])

  const locale = msg(lang).common.numberLocale
  const amount = order ? (order.amountCents / 100).toLocaleString(locale) : ''
  const currency = order?.currency === 'EGP' ? (lang === 'ar' ? 'ج.م' : 'EGP') : order?.currency ?? ''

  const paid = order?.status === 'paid'
  const failed = order?.status === 'failed'
  const pending = !error && (!order || order.status === 'pending')

  return (
    <div className="container-fluid raya-container py-5">
      <div className="row justify-content-center">
        <div className="col-12 col-md-8 col-lg-6">
          <div className="card border-0 shadow-sm">
            <div className="card-body p-4 p-md-5 text-center">
              {pending ? (
                <>
                  <div className="spinner-border text-primary mb-3" role="status" />
                  <h1 className="h5 fw-bold text-dark mb-2">{t.pendingTitle}</h1>
                  <p className="text-secondary mb-3">{t.pendingHint}</p>
                </>
              ) : paid ? (
                <>
                  <div className="display-6 text-success mb-2">✓</div>
                  <h1 className="h5 fw-bold text-dark mb-2">{t.paidTitle}</h1>
                  <p className="text-secondary mb-3">{t.paidHint}</p>
                </>
              ) : (
                <>
                  <div className="display-6 text-danger mb-2">✕</div>
                  <h1 className="h5 fw-bold text-dark mb-2">{t.failedTitle}</h1>
                  <p className="text-secondary mb-3">{failed ? t.failedHint : t.error}</p>
                </>
              )}

              {order ? (
                <ul className="list-unstyled small text-secondary mb-4">
                  <li className="mb-1">
                    {t.orderLabel}: <span dir="ltr">{order.reference}</span>
                  </li>
                  <li className="mb-1">
                    {t.amountLabel}: <strong className="text-dark">{amount} {currency}</strong>
                  </li>
                  {order.itemsText ? <li className="mb-1">{order.itemsText}</li> : null}
                  {order.mode === 'sandbox-simulation' ? (
                    <li className="mt-2 badge text-bg-warning">{t.sandboxBadge}</li>
                  ) : null}
                </ul>
              ) : null}

              <div className="d-flex flex-wrap gap-2 justify-content-center">
                <Link to={pathWithLang('/', lang)} className="btn btn-primary">
                  {t.backHome}
                </Link>
                {paid ? (
                  <Link to={pathWithLang('/account', lang)} className="btn btn-outline-secondary">
                    {t.account}
                  </Link>
                ) : (
                  <Link to={pathWithLang('/cart', lang)} className="btn btn-outline-secondary">
                    {t.backCart}
                  </Link>
                )}
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}
