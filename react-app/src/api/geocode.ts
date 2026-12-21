/**
 * Geocoding for the store map (search an address, or read an address from a point).
 *
 * Both calls go to Nominatim, OpenStreetMap's free geocoder:
 *  - no API key, no billing, CORS open, so the browser can call it directly;
 *  - usage policy asks for at most 1 request/second per client, a real
 *    Referer/User-Agent (the browser sends the site's Referer automatically),
 *    caching of results, and visible "© OpenStreetMap contributors" attribution.
 * The one-per-second rule and the cache live in this file.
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

/** Centre of Cairo, used when the map first mounts. */
export const CAIRO_CENTER: [number, number] = [30.0444, 31.2357]

/** Greater Cairo box (west, north, east, south). Searches are limited to it. */
export const CAIRO_VIEWBOX = { west: 30.75, north: 30.35, east: 31.7, south: 29.85 }

const ENDPOINT = 'https://nominatim.openstreetmap.org'
const MIN_GAP_MS = 1100
const SEARCH_LIMIT = 5

type NominatimPlace = {
  place_id: number
  lat: string
  lon: string
  display_name: string
  name?: string
  address?: Record<string, string>
}

let lastRequestAt = 0
const searchCache = new Map<string, Place[]>()
const reverseCache = new Map<string, Place | null>()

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

function sleep(ms: number, signal?: AbortSignal): Promise<void> {
  return new Promise((resolve, reject) => {
    let timer = 0
    const onAbort = () => {
      window.clearTimeout(timer)
      reject(new DOMException('aborted', 'AbortError'))
    }
    timer = window.setTimeout(() => {
      signal?.removeEventListener('abort', onAbort)
      resolve()
    }, ms)
    signal?.addEventListener('abort', onAbort, { once: true })
  })
}

/** Nominatim allows one request per second, so each call waits for its turn. */
async function throttle(signal?: AbortSignal): Promise<void> {
  const wait = lastRequestAt + MIN_GAP_MS - Date.now()
  if (wait > 0) await sleep(wait, signal)
  lastRequestAt = Date.now()
}

function shortTitle(p: NominatimPlace): string {
  const parts = [p.name || p.address?.road, p.address?.suburb || p.address?.neighbourhood || p.address?.city]
  const joined = parts.filter((part): part is string => Boolean(part)).join('، ')
  return joined || p.display_name.split(',')[0] || p.display_name
}

function toPlace(p: NominatimPlace): Place {
  return {
    id: String(p.place_id),
    title: shortTitle(p),
    label: p.display_name,
    lat: Number(p.lat),
    lon: Number(p.lon),
  }
}

export function formatCoords(lat: number, lon: number): string {
  return `${lat.toFixed(6)}, ${lon.toFixed(6)}`
}

async function requestSearch(q: string, signal?: AbortSignal): Promise<Place[]> {
  await throttle(signal)

  const params = new URLSearchParams({
    q,
    format: 'jsonv2',
    addressdetails: '1',
    limit: String(SEARCH_LIMIT),
    countrycodes: 'eg',
    'accept-language': 'ar',
    viewbox: `${CAIRO_VIEWBOX.west},${CAIRO_VIEWBOX.north},${CAIRO_VIEWBOX.east},${CAIRO_VIEWBOX.south}`,
    bounded: '1',
  })

  const res = await fetch(`${ENDPOINT}/search?${params.toString()}`, {
    signal,
    headers: { Accept: 'application/json' },
  })
  if (!res.ok) throw new GeocodeError(res.status)

  const rows = (await res.json()) as NominatimPlace[]
  return rows.map(toPlace)
}

/** Free-text address -> up to five candidate places inside Greater Cairo. */
export async function searchCairoAddress(query: string, signal?: AbortSignal): Promise<Place[]> {
  const q = query.trim()
  if (!q) return []

  const key = q.toLowerCase()
  const cached = searchCache.get(key)
  if (cached) return cached

  let places = await requestSearch(q, signal)

  // Free-text matching wants every word to match a real place, so
  // "صلاح سالم مدينة نصر" finds nothing when OSM files that street under a
  // different district. Retry once without the trailing word before giving up.
  const words = q.split(/\s+/)
  if (places.length === 0 && words.length >= 3) {
    places = await requestSearch(words.slice(0, -1).join(' '), signal)
  }

  searchCache.set(key, places)
  return places
}

/** A point on the map -> the address at that point. Null when there is none. */
export async function reverseGeocode(lat: number, lon: number, signal?: AbortSignal): Promise<Place | null> {
  const key = `${lat.toFixed(5)},${lon.toFixed(5)}`
  const cached = reverseCache.get(key)
  if (cached !== undefined) return cached

  await throttle(signal)

  const params = new URLSearchParams({
    lat: String(lat),
    lon: String(lon),
    format: 'jsonv2',
    addressdetails: '1',
    zoom: '18',
    'accept-language': 'ar',
  })

  const res = await fetch(`${ENDPOINT}/reverse?${params.toString()}`, {
    signal,
    headers: { Accept: 'application/json' },
  })
  if (!res.ok) throw new GeocodeError(res.status)

  const row = (await res.json()) as NominatimPlace | { error?: string }
  const place = 'place_id' in row ? toPlace(row) : null
  reverseCache.set(key, place)
  return place
}
