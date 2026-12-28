import { useEffect, useRef, useState } from 'react'
import { fetchGoogleClientId } from '../api/authApi'
import type { Lang } from '../types/home'

type GoogleAccountsId = {
  initialize: (config: Record<string, unknown>) => void
  renderButton: (parent: HTMLElement, options: Record<string, unknown>) => void
}

declare global {
  interface Window {
    google?: { accounts?: { id?: GoogleAccountsId } }
  }
}

let googleScript: Promise<void> | null = null

function loadGoogleScript(): Promise<void> {
  if (typeof window === 'undefined') return Promise.reject(new Error('no window'))
  if (window.google?.accounts?.id) return Promise.resolve()
  if (googleScript) return googleScript
  googleScript = new Promise<void>((resolve, reject) => {
    const script = document.createElement('script')
    script.src = 'https://accounts.google.com/gsi/client'
    script.async = true
    script.defer = true
    script.dataset.googleGsi = 'true'
    script.onload = () => resolve()
    script.onerror = () => {
      googleScript = null
      reject(new Error('Google script could not be loaded'))
    }
    document.head.appendChild(script)
  })
  return googleScript
}

type Props = {
  lang: Lang
  disabled?: boolean
  /** Called with Google's ID token ("credential") after the person picks an account. */
  onCredential: (credential: string) => void | Promise<void>
}

/**
 * Google's own "Continue with Google" button (Google Identity Services).
 * It stays hidden when the API has no Google client configured, so the
 * email/password login keeps working on its own.
 */
export function GoogleSignInButton({ lang, disabled, onCredential }: Props) {
  const holder = useRef<HTMLDivElement | null>(null)
  const [clientId, setClientId] = useState<string | null>(null)
  const [unavailable, setUnavailable] = useState(false)
  const handler = useRef(onCredential)
  handler.current = onCredential

  useEffect(() => {
    let cancelled = false
    void fetchGoogleClientId().then((id) => {
      if (!cancelled) setClientId(id)
    })
    return () => {
      cancelled = true
    }
  }, [])

  useEffect(() => {
    if (!clientId || !holder.current) return
    let cancelled = false
    void (async () => {
      try {
        await loadGoogleScript()
        const googleId = window.google?.accounts?.id
        if (cancelled || !googleId || !holder.current) return
        googleId.initialize({
          client_id: clientId,
          ux_mode: 'popup',
          auto_select: false,
          cancel_on_tap_outside: true,
          callback: (response: { credential?: string }) => {
            if (response?.credential) {
              void handler.current(response.credential)
            }
          },
        })
        holder.current.innerHTML = ''
        googleId.renderButton(holder.current, {
          type: 'standard',
          theme: 'outline',
          size: 'large',
          text: 'continue_with',
          shape: 'rectangular',
          logo_alignment: 'center',
          locale: lang === 'ar' ? 'ar' : 'en',
          width: 336,
        })
      } catch {
        if (!cancelled) setUnavailable(true)
      }
    })()
    return () => {
      cancelled = true
    }
  }, [clientId, lang])

  if (unavailable || !clientId) return null

  return (
    <div className="mb-3">
      <div className="d-flex align-items-center gap-2 text-secondary small mb-3">
        <span className="flex-grow-1 border-top" />
        <span>{lang === 'ar' ? 'أو' : 'or'}</span>
        <span className="flex-grow-1 border-top" />
      </div>
      <div
        ref={holder}
        className={`d-flex justify-content-center${disabled ? ' pe-none opacity-50' : ''}`}
      />
    </div>
  )
}
