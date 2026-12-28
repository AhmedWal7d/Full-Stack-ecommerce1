/** رد `POST /api/web/checkout/payment-intent` */
export type CreatePaymentIntentResponse = {
  clientSecret?: string | null
  publishableKey: string
  amountMinor: number
  currency: string
  hostedCheckoutUrl: string
  sessionId: string
}

/** رد `POST /api/web/checkout/paymob/session` */
export type PaymobCheckoutResponse = {
  reference: string
  checkoutUrl: string
  amountCents: number
  currency: string
  /** paymob = بوابة Paymob الحقيقية (وضع الاختبار)، sandbox-simulation = صفحة اختبار محلية */
  mode: string
}

/** رد `GET /api/web/checkout/paymob/orders/{reference}` */
export type PaymentOrderStatus = {
  reference: string
  status: 'pending' | 'paid' | 'failed'
  amountCents: number
  currency: string
  itemsText?: string | null
  mode?: string | null
  createdAt?: string | null
  paidAt?: string | null
}
