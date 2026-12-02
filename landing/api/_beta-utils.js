export const BETA_CAPACITY = 100
export const EMAIL_RE = /^[^\s@]+@[^\s@]+\.[^\s@]+$/

export function getAppsScriptUrl() {
  return (process.env.GOOGLE_APPS_SCRIPT_URL || process.env.VITE_API_URL || '').trim()
}

export function sanitizeField(value, maxLen) {
  if (typeof value !== 'string') return ''
  return value.trim().replace(/\s+/g, ' ').slice(0, maxLen)
}

export function normalizeStats(data) {
  if (!data || typeof data !== 'object') return null
  const rawCount = Number(data.registeredCount)
  if (!Number.isFinite(rawCount) || rawCount < 0) return null

  const registeredCount = Math.floor(rawCount)
  const rawCap = Number(data.capacity)
  const capacity = Number.isFinite(rawCap) && rawCap > 0 ? Math.floor(rawCap) : BETA_CAPACITY
  const remainingSpots = Math.max(0, capacity - registeredCount)
  const isFull = registeredCount >= capacity || data.isFull === true

  return {
    registeredCount,
    capacity,
    remainingSpots: isFull ? 0 : remainingSpots,
    isFull,
  }
}

export async function parseUpstreamJson(response) {
  const text = await response.text()
  try {
    return { ok: true, data: JSON.parse(text) }
  } catch {
    return { ok: false, data: null }
  }
}
