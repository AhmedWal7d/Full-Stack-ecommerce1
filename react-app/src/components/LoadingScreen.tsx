import { useEffect, useState } from 'react'
import { LogoMark } from './brand/Logo'

type Props = { visible: boolean }

export function LoadingScreen({ visible }: Props) {
  const [mounted, setMounted] = useState(true)

  useEffect(() => {
    if (!visible) {
      const id = window.setTimeout(() => setMounted(false), 450)
      return () => window.clearTimeout(id)
    }
    setMounted(true)
    return undefined
  }, [visible])

  if (!mounted) return null

  return (
    <div className={`dk-loader ${visible ? '' : 'is-hidden'}`} role="status" aria-live="polite">
      <div className="dk-loader__inner">
        <div className="dk-loader__mark">
          <LogoMark size={54} />
        </div>
        <p className="dk-loader__name">دكان</p>
        <p className="dk-loader__text">بنجهّز المتجر… لحظة واحدة</p>
        <div className="dk-loader__bar">
          <span />
        </div>
      </div>
    </div>
  )
}
