import { useCallback, useEffect, useRef, useState, type FormEvent } from 'react'
import L from 'leaflet'
import { MapContainer, Marker, Popup, TileLayer, Tooltip, useMap, useMapEvents } from 'react-leaflet'
import 'leaflet/dist/leaflet.css'
import './map.css'
import {
  GeocodeError,
  formatCoords,
  isAbortError,
  reverseGeocode,
  searchCairoAddress,
  type Place,
} from '../../api/geocode'
import type { Lang } from '../../types/home'

/**
 * The store's own pin, at City Stars in Nasr City (سيتي ستارز، مدينة نصر).
 * The coordinates are the ones Nominatim returns for "City Stars Mall, Nasr City, Cairo"
 * (OSM shop=mall), so the pin and the written address below describe the same place.
 */
const STORE_POINT = { lat: 30.0732681, lon: 31.3458693 }

const TEXT = {
  ar: {
    searchLabel: 'اكتب عنوان في القاهرة',
    placeholder: 'مثال: مدينة نصر',
    search: 'اعرضه على الخريطة',
    searching: 'بندوّر…',
    suggestions: 'أو جرّب:',
    storeTitle: 'فرعنا',
    storeAddress: 'سيتي ستارز، مدينة نصر، القاهرة',
    storeHours: 'من ١٠ الصبح لـ ١٠ بالليل، السبت–الخميس',
    showStore: 'اعرض الفرع على الخريطة',
    storePin: 'فرع دكان — سيتي ستارز، مدينة نصر',
    storeLabel: 'دكان — سيتي ستارز، مدينة نصر',
    pickedTitle: 'النقطة اللي اخترتها',
    resultsTitle: 'نتايج البحث',
    empty: 'مفيش نتايج للعنوان ده جوه القاهرة. جرّب تكتب الشارع مع الحي أو المنطقة.',
    error: 'مش قادر أوصل لخدمة العناوين دلوقتي. جرّب تاني بعد لحظة.',
    rateLimited: 'خدمة العناوين طلبت استنى ثانية قبل المحاولة الجديدة. جرّب تاني.',
    hint: 'الخريطة بتغطي القاهرة الكبرى، والأسماء بتيجي من OpenStreetMap عن طريق Nominatim. تدوس على أي نقطة تقرأ عنوانها.',
    coords: 'الإحداثيات',
    copy: 'انسخ الإحداثيات',
    copied: 'اتنسخت',
    copyFailed: 'المتصفح منع النسخ — انسخ الأرقام بإيدك.',
    openGoogle: 'افتح في خرائط جوجل',
    clear: 'امسح النقطة',
    tilesFailed: 'صور الخريطة مش بتحمّل دلوقتي — اتأكد من الاتصال بالإنترنت.',
    mapLabel: 'خريطة القاهرة',
  },
  en: {
    searchLabel: 'Type a Cairo address',
    placeholder: 'e.g. Nasr City',
    search: 'Show it on the map',
    searching: 'Searching…',
    suggestions: 'Or try:',
    storeTitle: 'Our branch',
    storeAddress: 'City Stars, Nasr City, Cairo',
    storeHours: '10am to 10pm, Saturday to Thursday',
    showStore: 'Show the branch on the map',
    storePin: 'Dakkan store — City Stars, Nasr City',
    storeLabel: 'Dakkan — City Stars, Nasr City',
    pickedTitle: 'The point you picked',
    resultsTitle: 'Search results',
    empty: 'Nothing in Cairo matches that address. Try the street plus the district.',
    error: 'The address service is not answering right now. Try again in a moment.',
    rateLimited: 'The address service asked us to wait a second. Try again.',
    hint: 'The map covers Greater Cairo and its place names come from OpenStreetMap through Nominatim. Click any point to read its address.',
    coords: 'Coordinates',
    copy: 'Copy coordinates',
    copied: 'Copied',
    copyFailed: 'The browser blocked copying — copy the numbers by hand.',
    openGoogle: 'Open in Google Maps',
    clear: 'Clear the point',
    tilesFailed: 'Map images are not loading right now — check your connection.',
    mapLabel: 'Cairo map',
  },
} as const

const SUGGESTIONS = {
  ar: ['وسط البلد', 'مدينة نصر', 'المعادي', 'سيتي ستارز'],
  en: ['Downtown', 'Nasr City', 'Maadi', 'City Stars'],
} as const

type Status = 'idle' | 'loading' | 'done' | 'empty' | 'error' | 'rate'

type Focus = { lat: number; lon: number; zoom: number }

function pinIcon(kind: 'store' | 'picked') {
  // A divIcon keeps the pin as HTML + CSS: no marker image paths to break under Vite.
  return L.divIcon({
    className: `dk-pin dk-pin--${kind}`,
    html: '<span></span>',
    iconSize: [24, 24],
    iconAnchor: [12, 24],
    popupAnchor: [0, -22],
  })
}

const STORE_ICON = pinIcon('store')
const PICKED_ICON = pinIcon('picked')

function FlyTo({ target }: { target: Focus | null }) {
  const map = useMap()

  useEffect(() => {
    if (!target) return
    map.flyTo([target.lat, target.lon], target.zoom, { duration: 0.8 })
  }, [map, target])

  return null
}

function ClickToPick({ onPick }: { onPick: (lat: number, lon: number) => void }) {
  useMapEvents({
    click: (event) => onPick(event.latlng.lat, event.latlng.lng),
  })
  return null
}

export function CairoMap({ lang }: { lang: Lang }) {
  const t = TEXT[lang]
  const [query, setQuery] = useState('')
  const [results, setResults] = useState<Place[]>([])
  const [picked, setPicked] = useState<Place | null>(null)
  const [focus, setFocus] = useState<Focus | null>(null)
  const [status, setStatus] = useState<Status>('idle')
  const [tilesFailed, setTilesFailed] = useState(false)
  const [copied, setCopied] = useState<'ok' | 'failed' | null>(null)

  const searchAbort = useRef<AbortController | null>(null)
  const reverseAbort = useRef<AbortController | null>(null)

  useEffect(
    () => () => {
      searchAbort.current?.abort()
      reverseAbort.current?.abort()
    },
    [],
  )

  const runSearch = async (raw: string) => {
    const q = raw.trim()
    if (!q) return

    searchAbort.current?.abort()
    const controller = new AbortController()
    searchAbort.current = controller

    setStatus('loading')
    setResults([])

    try {
      const found = await searchCairoAddress(q, controller.signal)
      if (controller.signal.aborted) return
      setResults(found)
      if (found.length === 0) {
        setStatus('empty')
        return
      }
      setPicked(found[0])
      setFocus({ lat: found[0].lat, lon: found[0].lon, zoom: 16 })
      setStatus('done')
    } catch (err) {
      if (isAbortError(err)) return
      setStatus(err instanceof GeocodeError && err.status === 429 ? 'rate' : 'error')
    }
  }

  const onMapPick = useCallback(
    async (lat: number, lon: number) => {
      reverseAbort.current?.abort()
      const controller = new AbortController()
      reverseAbort.current = controller

      setStatus('loading')
      setResults([])

      try {
        const place = await reverseGeocode(lat, lon, controller.signal)
        if (controller.signal.aborted) return
        setPicked(
          place ?? {
            id: `${lat},${lon}`,
            title: TEXT[lang].pickedTitle,
            label: formatCoords(lat, lon),
            lat,
            lon,
          },
        )
        setStatus('done')
      } catch (err) {
        if (isAbortError(err)) return
        setStatus(err instanceof GeocodeError && err.status === 429 ? 'rate' : 'error')
      }
    },
    [lang],
  )

  const onCopy = async () => {
    if (!picked) return
    try {
      await navigator.clipboard.writeText(formatCoords(picked.lat, picked.lon))
      setCopied('ok')
    } catch {
      setCopied('failed')
    }
    window.setTimeout(() => setCopied(null), 2000)
  }

  const showStore = () => {
    setPicked(null)
    setResults([])
    setStatus('idle')
    setFocus({ lat: STORE_POINT.lat, lon: STORE_POINT.lon, zoom: 16 })
  }

  const statusText =
    status === 'empty'
      ? t.empty
      : status === 'error'
        ? t.error
        : status === 'rate'
          ? t.rateLimited
          : ''

  return (
    <div className="dk-map-card">
      <div className="dk-map-card__side">
        <form
          className="dk-map-search"
          onSubmit={(event: FormEvent) => {
            event.preventDefault()
            void runSearch(query)
          }}
        >
          <label className="dk-map-search__label" htmlFor="dk-map-query">
            {t.searchLabel}
          </label>
          <div className="dk-map-search__row">
            <input
              id="dk-map-query"
              className="form-control"
              value={query}
              onChange={(event) => setQuery(event.target.value)}
              placeholder={t.placeholder}
              autoComplete="off"
            />
            <button type="submit" className="dk-btn-primary" disabled={status === 'loading'}>
              {status === 'loading' ? t.searching : t.search}
            </button>
          </div>
        </form>

        <div className="dk-map-chips">
          <span className="dk-map-chips__label">{t.suggestions}</span>
          {SUGGESTIONS[lang].map((label) => (
            <button
              key={label}
              type="button"
              className="dk-map-chips__chip"
              onClick={() => {
                setQuery(label)
                void runSearch(label)
              }}
            >
              {label}
            </button>
          ))}
          <button type="button" className="dk-map-chips__chip dk-map-chips__chip--store" onClick={showStore}>
            {t.showStore}
          </button>
        </div>

        {statusText ? (
          <p className={`dk-map-status${status === 'empty' ? ' dk-map-status--info' : ''}`} role="status">
            {statusText}
          </p>
        ) : null}

        {picked ? (
          <div className="dk-map-picked">
            <span className="dk-map-picked__label">{t.coords}</span>
            <strong className="dk-map-picked__name">{picked.title}</strong>
            <p className="dk-map-picked__address">{picked.label}</p>
            <code className="dk-map-picked__coords">{formatCoords(picked.lat, picked.lon)}</code>
            <div className="dk-map-picked__actions">
              <button type="button" className="dk-btn-ghost" onClick={() => void onCopy()}>
                {copied === 'ok' ? t.copied : t.copy}
              </button>
              <a
                className="dk-btn-ghost"
                href={`https://www.google.com/maps/search/?api=1&query=${picked.lat},${picked.lon}`}
                target="_blank"
                rel="noreferrer"
              >
                {t.openGoogle}
              </a>
              <button type="button" className="dk-btn-ghost" onClick={() => setPicked(null)}>
                {t.clear}
              </button>
            </div>
            {copied === 'failed' ? <p className="dk-map-status">{t.copyFailed}</p> : null}
          </div>
        ) : (
          <div className="dk-map-store">
            <span className="dk-map-store__label">{t.storeTitle}</span>
            <strong className="dk-map-store__name">{t.storeAddress}</strong>
            <span className="dk-map-store__hours">{t.storeHours}</span>
          </div>
        )}

        {results.length > 1 ? (
          <div className="dk-map-results">
            <span className="dk-map-results__title">{t.resultsTitle}</span>
            <ul className="dk-map-results__list">
              {results.map((place) => (
                <li key={place.id}>
                  <button
                    type="button"
                    className={`dk-map-results__item${picked?.id === place.id ? ' is-active' : ''}`}
                    onClick={() => {
                      setPicked(place)
                      setFocus({ lat: place.lat, lon: place.lon, zoom: 16 })
                    }}
                  >
                    <strong>{place.title}</strong>
                    <span>{place.label}</span>
                  </button>
                </li>
              ))}
            </ul>
          </div>
        ) : null}

        <p className="dk-map-hint">{t.hint}</p>
      </div>

      <div className="dk-map-canvas">
        {tilesFailed ? <p className="dk-map-tiles-error">{t.tilesFailed}</p> : null}
        <MapContainer
          center={[STORE_POINT.lat, STORE_POINT.lon]}
          zoom={14}
          scrollWheelZoom={false}
          className="dk-map-leaflet"
          aria-label={t.mapLabel}
        >
          <TileLayer
            url="https://tile.openstreetmap.org/{z}/{x}/{y}.png"
            attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
            maxZoom={19}
            eventHandlers={{ tileerror: () => setTilesFailed(true) }}
          />
          <ClickToPick onPick={(lat, lon) => void onMapPick(lat, lon)} />
          <FlyTo target={focus} />

          <Marker position={[STORE_POINT.lat, STORE_POINT.lon]} icon={STORE_ICON}>
            {/* Permanent label on the pin: the place is written on the map itself, not only in the side card. */}
            <Tooltip
              permanent
              direction="top"
              offset={[0, -24]}
              opacity={1}
              className="dk-pin-label"
            >
              <span dir={lang === 'ar' ? 'rtl' : 'ltr'} lang={lang}>
                {t.storeLabel}
              </span>
            </Tooltip>
            <Popup>
              <div dir={lang === 'ar' ? 'rtl' : 'ltr'}>{t.storePin}</div>
            </Popup>
          </Marker>

          {picked ? (
            <Marker position={[picked.lat, picked.lon]} icon={PICKED_ICON}>
              <Popup>
                <div dir={lang === 'ar' ? 'rtl' : 'ltr'}>
                  <strong>{picked.title}</strong>
                  <br />
                  {picked.label}
                </div>
              </Popup>
            </Marker>
          ) : null}
        </MapContainer>
      </div>
    </div>
  )
}
