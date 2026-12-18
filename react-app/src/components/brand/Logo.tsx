type Props = {
  size?: number
  withWordmark?: boolean
  tagline?: string
}

/** دكان brand mark: a shop awning over a storefront body. */
export function LogoMark({ size = 44 }: { size?: number }) {
  return (
    <svg
      width={size * 0.6}
      height={size * 0.6}
      viewBox="0 0 32 32"
      fill="none"
      aria-hidden
      focusable="false"
    >
      <path
        d="M5.6 13.2 8 6.6A2.2 2.2 0 0 1 10.1 5.1h11.8a2.2 2.2 0 0 1 2.1 1.5l2.4 6.6H5.6Z"
        fill="currentColor"
      />
      <path
        d="M7.2 15.1h17.6v10.2a2.1 2.1 0 0 1-2.1 2.1H9.3a2.1 2.1 0 0 1-2.1-2.1V15.1Z"
        fill="currentColor"
        opacity=".55"
      />
      <path d="M13.1 19.4h5.8v8h-5.8z" fill="currentColor" opacity=".95" />
    </svg>
  )
}

export function Logo({ withWordmark = true, tagline }: Props) {
  return (
    <>
      <span className="dk-logo__mark" aria-hidden>
        <LogoMark size={44} />
      </span>
      {withWordmark ? (
        <span className="dk-logo__word">
          <span className="dk-logo__name">دكان</span>
          <span className="dk-logo__tag">{tagline ?? 'DAKKAN STORE'}</span>
        </span>
      ) : null}
    </>
  )
}
