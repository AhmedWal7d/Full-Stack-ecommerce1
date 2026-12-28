import type { Lang } from '../types/home'
import type { ApiErrorBody } from '../types/auth'
import type {
  CreatePaymentIntentResponse,
  PaymentOrderStatus,
  PaymobCheckoutResponse,
} from '../types/checkout'
import { CartApiError } from './cartApi'

function apiBase(): string {
  const fromEnv = import.meta.env.VITE_API_BASE_URL as string | undefined
  return fromEnv?.replace(/\/$/, '') ?? ''
}

function withLang(path: string, lang: Lang): string {
  const sep = path.includes('?') ? '&' : '?'
  return `${apiBase()}${path}${sep}lang=${lang}`
}

async function parseBody(res: Response): Promise<unknown> {
  const text = await res.text()
  if (!text) return {}
  try {
    return JSON.parse(text) as unknown
  } catch {
    return { message: text }
  }
}

function getErrorMessage(body: unknown): string {
  if (body && typeof body === 'object') {
    const b = body as ApiErrorBody & { message?: string }
    if (typeof b.message === 'string' && b.message) return b.message
    if (Array.isArray(b.details) && b.details.length) return b.details.join(' — ')
    if (typeof b.error === 'string' && b.error) return b.error
  }
  return 'Request failed'
}

function authHeaders(token: string): Record<string, string> {
  return {
    Authorization: `Bearer ${token}`,
    Accept: 'application/json',
  }
}

/** `POST /api/web/checkout/payment-intent?lang=` — يعيد رابط Stripe Checkout في `hostedCheckoutUrl`. */
export async function apiCreatePaymentIntent(
  lang: Lang,
  token: string,
): Promise<CreatePaymentIntentResponse> {
  const res = await fetch(withLang('/api/web/checkout/payment-intent', lang), {
    method: 'POST',
    headers: { ...authHeaders(token), 'Content-Type': 'application/json' },
    body: '{}',
  })
  const body = await parseBody(res)
  if (!res.ok) {
    throw new CartApiError(getErrorMessage(body), res.status, body)
  }
  const raw = body as Record<string, unknown>
  const hosted =
    typeof raw.hostedCheckoutUrl === 'string' && raw.hostedCheckoutUrl.length > 0
      ? raw.hostedCheckoutUrl
      : null
  if (!hosted) {
    throw new CartApiError('Missing checkout URL', res.status, body)
  }
  return {
    clientSecret: raw.clientSecret as string | null | undefined,
    publishableKey: String(raw.publishableKey ?? ''),
    amountMinor: Number(raw.amountMinor),
    currency: String(raw.currency ?? ''),
    hostedCheckoutUrl: hosted,
    sessionId: String(raw.sessionId ?? ''),
  }
}

/** `POST /api/web/checkout/paymob/session?lang=` — ينشئ الطلب على السيرفر ويرجع رابط بوابة الدفع. */
export async function apiCreatePaymobCheckout(
  lang: Lang,
  token: string,
): Promise<PaymobCheckoutResponse> {
  const res = await fetch(withLang('/api/web/checkout/paymob/session', lang), {
    method: 'POST',
    headers: { ...authHeaders(token), 'Content-Type': 'application/json' },
    body: JSON.stringify({ returnBaseUrl: window.location.origin }),
  })
  const body = await parseBody(res)
  if (!res.ok) {
    throw new CartApiError(getErrorMessage(body), res.status, body)
  }
  const raw = body as Record<string, unknown>
  const checkoutUrl = typeof raw.checkoutUrl === 'string' ? raw.checkoutUrl : ''
  if (!checkoutUrl) {
    throw new CartApiError('Missing checkout URL', res.status, body)
  }
  return {
    reference: String(raw.reference ?? ''),
    checkoutUrl,
    amountCents: Number(raw.amountCents ?? 0),
    currency: String(raw.currency ?? 'EGP'),
    mode: String(raw.mode ?? ''),
  }
}

/** `GET /api/web/checkout/paymob/orders/{reference}` — حالة الطلب (المصدر: callback البوابة). */
export async function apiGetPaymentOrder(
  lang: Lang,
  token: string,
  reference: string,
): Promise<PaymentOrderStatus> {
  const res = await fetch(
    withLang(`/api/web/checkout/paymob/orders/${encodeURIComponent(reference)}`, lang),
    { headers: authHeaders(token) },
  )
  const body = await parseBody(res)
  if (!res.ok) {
    throw new CartApiError(getErrorMessage(body), res.status, body)
  }
  const raw = body as Record<string, unknown>
  return {
    reference: String(raw.reference ?? reference),
    status: (raw.status as PaymentOrderStatus['status']) ?? 'pending',
    amountCents: Number(raw.amountCents ?? 0),
    currency: String(raw.currency ?? 'EGP'),
    itemsText: (raw.itemsText as string | null) ?? null,
    mode: (raw.mode as string | null) ?? null,
    createdAt: (raw.createdAt as string | null) ?? null,
    paidAt: (raw.paidAt as string | null) ?? null,
  }
}

/** صفحة الاختبار فقط: تأكيد دفع محاكى لطلب أُنشئ بدون مفاتيح بوابة. */
export async function apiConfirmSandboxPayment(
  lang: Lang,
  token: string,
  reference: string,
): Promise<PaymentOrderStatus> {
  const res = await fetch(
    withLang(`/api/web/checkout/paymob/sandbox/${encodeURIComponent(reference)}/confirm`, lang),
    {
      method: 'POST',
      headers: { ...authHeaders(token), 'Content-Type': 'application/json' },
      body: JSON.stringify({ simulatedResult: 'paid' }),
    },
  )
  const body = await parseBody(res)
  if (!res.ok) {
    throw new CartApiError(getErrorMessage(body), res.status, body)
  }
  const raw = body as Record<string, unknown>
  return {
    reference: String(raw.reference ?? reference),
    status: (raw.status as PaymentOrderStatus['status']) ?? 'pending',
    amountCents: Number(raw.amountCents ?? 0),
    currency: String(raw.currency ?? 'EGP'),
    itemsText: (raw.itemsText as string | null) ?? null,
    mode: (raw.mode as string | null) ?? null,
    createdAt: (raw.createdAt as string | null) ?? null,
    paidAt: (raw.paidAt as string | null) ?? null,
  }
}

/** يتحقق من توقيع Paymob في صفحة الرجوع ويثبّت حالة الطلب (بديل لو الـwebhook اتأخر). */
export async function apiConfirmPaymobReturn(
  lang: Lang,
  token: string,
  reference: string,
  params: Record<string, string>,
): Promise<PaymentOrderStatus> {
  const res = await fetch(
    withLang(`/api/web/checkout/paymob/return/${encodeURIComponent(reference)}`, lang),
    {
      method: 'POST',
      headers: { ...authHeaders(token), 'Content-Type': 'application/json' },
      body: JSON.stringify(params),
    },
  )
  const body = await parseBody(res)
  if (!res.ok) {
    throw new CartApiError(getErrorMessage(body), res.status, body)
  }
  const raw = body as Record<string, unknown>
  return {
    reference: String(raw.reference ?? reference),
    status: (raw.status as PaymentOrderStatus['status']) ?? 'pending',
    amountCents: Number(raw.amountCents ?? 0),
    currency: String(raw.currency ?? 'EGP'),
    itemsText: (raw.itemsText as string | null) ?? null,
    mode: (raw.mode as string | null) ?? null,
    createdAt: (raw.createdAt as string | null) ?? null,
    paidAt: (raw.paidAt as string | null) ?? null,
  }
}
