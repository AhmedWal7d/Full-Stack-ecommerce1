/**
 * Geocoding for the store map (search an address, or read the address of a point).
 *
 * The browser never calls the geocoder itself. These helpers call the store's own
 * API — /api/web/geocode/search and /api/web/geocode/reverse — and the Spring Boot
 * service behind them owns one shared rate limit and one shared cache for the
 * whole site. That is what Nominatim's usage policy asks for: its limit applies to
 * the application, i.e. the sum of every visitor, not to one browser, and it asks
 * for a proxy, cached results and a provider that can be switched without shipping
 * a new app. The place names still come from OpenStreetMap through Nominatim, so
 * the map keeps the attribution.
 */

export type Place = {
  /** Stable id for React keys and cache entries. */
  id: string
  /** Short name for lists: street, or street + district. */
  title: string
  /** Full display name as the geocoder returns it. */
  label: string
  lat: number
  lon: number
}

/** Per-tab cache: a repeated query in the same visit costs one request, not two. */
const cache = new Map<string, Place[]>()

export class GeocodeError extends Error {
  status: number

  constructor(status: number) {
    super(`geocoder returned ${status}`)
    this.name = 'GeocodeError'
    this.status = status
  }
}

export function isAbortError(err: unknown): boolean {
  return err instanceof DOMException && err.name === 'AbortError'
}

export function formatCoords(lat: number, lon: number): string {
  return `${lat.toFixed(6)}, ${lon.toFixed(6)}`
}

function apiBase(): string {
  const fromEnv = import.meta.env.VITE_API_BASE_URL as string | undefined
  return fromEnv?.replace(/\/$/, '') ?? ''
}

async function getJson<T>(path: string, signal?: AbortSignal): Promise<T | null> {
  const res = await fetch(`${apiBase()}${path}`, {
    signal,
    headers: { Accept: 'application/json' },
  })
  // 204 means "this point has no address", which is a normal answer.
  if (res.status === 204) return null
  // 429 means the store's geocoding queue is full or the provider is limiting us.
  if (!res.ok) throw new GeocodeError(res.status)
  return (await res.json()) as T
}

/** Free-text address -> up to five candidate places inside Greater Cairo. */
export async function searchCairoAddress(query: string, signal?: AbortSignal): Promise<Place[]> {
  const q = query.trim()
  if (!q) return []

  const key = q.toLowerCase()
  const cached = cache.get(key)
  if (cached) return cached

  const places = (await getJson<Place[]>(`/api/web/geocode/search?q=${encodeURIComponent(q)}&limit=5`, signal)) ?? []
  cache.set(key, places)
  return places
}

/** A point on the map -> the address at that point. Null when there is none. */
export async function reverseGeocode(lat: number, lon: number, signal?: AbortSignal): Promise<Place | null> {
  return getJson<Place>(`/api/web/geocode/reverse?lat=${lat}&lon=${lon}`, signal)
}
