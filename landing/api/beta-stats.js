import {
  getAppsScriptUrl,
  normalizeStats,
  parseUpstreamJson,
} from './_beta-utils.js'

export default async function handler(req, res) {
  res.setHeader('Cache-Control', 'no-store, max-age=0')

  if (req.method !== 'GET') {
    res.setHeader('Allow', ['GET'])
    return res.status(405).json({
      success: false,
      code: 'METHOD_NOT_ALLOWED',
      error: `Method ${req.method} Not Allowed`,
    })
  }

  const appsScriptUrl = getAppsScriptUrl()
  if (!appsScriptUrl) {
    console.error('GOOGLE_APPS_SCRIPT_URL environment variable is not configured.')
    return res.status(500).json({
      success: false,
      code: 'CONFIG_ERROR',
      error: 'Beta statistics service is not configured.',
    })
  }

  try {
    const separator = appsScriptUrl.includes('?') ? '&' : '?'
    const response = await fetch(`${appsScriptUrl}${separator}action=stats`, {
      method: 'GET',
      redirect: 'follow',
      cache: 'no-store',
    })

    const parsed = await parseUpstreamJson(response)
    if (!response.ok || !parsed.ok || parsed.data?.success !== true) {
      return res.status(502).json({
        success: false,
        code: 'UPSTREAM_INVALID',
        error: 'Unable to load beta registration count right now.',
      })
    }

    const stats = normalizeStats(parsed.data)
    if (!stats) {
      return res.status(502).json({
        success: false,
        code: 'UPSTREAM_INVALID',
        error: 'Invalid beta statistics payload.',
      })
    }

    // Explicitly whitelist ONLY public non-PII capacity fields
    return res.status(200).json({
      success: true,
      registeredCount: stats.registeredCount,
      capacity: stats.capacity,
      remainingSpots: stats.remainingSpots,
      isFull: stats.isFull,
    })
  } catch (err) {
    console.error('Error fetching beta stats:', err?.message || err)
    return res.status(502).json({
      success: false,
      code: 'UPSTREAM_ERROR',
      error: 'Unable to fetch beta statistics.',
    })
  }
}
