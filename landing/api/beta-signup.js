import {
  BETA_CAPACITY,
  EMAIL_RE,
  getAppsScriptUrl,
  normalizeStats,
  parseUpstreamJson,
  sanitizeField,
} from './_beta-utils.js'

export default async function handler(req, res) {
  res.setHeader('Cache-Control', 'no-store, max-age=0')

  if (req.method !== 'POST') {
    res.setHeader('Allow', ['POST'])
    return res.status(405).json({
      success: false,
      code: 'METHOD_NOT_ALLOWED',
      error: `Method ${req.method} Not Allowed`,
    })
  }

  let body = req.body
  if (typeof body === 'string') {
    try {
      body = JSON.parse(body)
    } catch {
      body = null
    }
  }

  if (!body || typeof body !== 'object') {
    return res.status(400).json({
      success: false,
      code: 'VALIDATION_ERROR',
      error: 'Invalid JSON request body.',
    })
  }

  const name = sanitizeField(body.name, 100)
  const email = sanitizeField(body.email, 254)
  const city = sanitizeField(body.city, 100)

  if (!name || !email || !city || !EMAIL_RE.test(email)) {
    return res.status(400).json({
      success: false,
      code: 'VALIDATION_ERROR',
      error: 'Please provide a valid name, email address, and city.',
    })
  }

  const appsScriptUrl = getAppsScriptUrl()
  if (!appsScriptUrl) {
    console.error('GOOGLE_APPS_SCRIPT_URL environment variable is not configured.')
    return res.status(500).json({
      success: false,
      code: 'CONFIG_ERROR',
      error: 'Server configuration error: beta signup endpoint missing.',
    })
  }

  try {
    const response = await fetch(appsScriptUrl, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      redirect: 'follow',
      body: JSON.stringify({ name, email, city }),
    })

    const parsed = await parseUpstreamJson(response)
    if (!response.ok || !parsed.ok) {
      return res.status(502).json({
        success: false,
        code: 'UPSTREAM_ERROR',
        error: 'Unable to process signup right now. Please try again.',
      })
    }

    const data = parsed.data
    const stats = normalizeStats(data)

    if (data.code === 'FULL' || data.status === 'full') {
      return res.status(409).json({
        success: false,
        code: 'FULL',
        error:
          data.error ||
          "We're currently full! We've reached our initial 100 beta tester limit.",
        registeredCount: stats ? stats.registeredCount : BETA_CAPACITY,
        capacity: stats ? stats.capacity : BETA_CAPACITY,
        remainingSpots: 0,
        isFull: true,
      })
    }

    if (data.code === 'DUPLICATE_EMAIL' || data.status === 'duplicate') {
      return res.status(409).json({
        success: false,
        code: 'DUPLICATE_EMAIL',
        error: data.error || 'This email is already on the RYDA beta list.',
        ...(stats || {}),
      })
    }

    if (data.code === 'VALIDATION_ERROR') {
      return res.status(400).json({
        success: false,
        code: 'VALIDATION_ERROR',
        error: data.error || 'Please provide a valid name, email address, and city.',
      })
    }

    if (data.code === 'LOCK_TIMEOUT') {
      return res.status(503).json({
        success: false,
        code: 'LOCK_TIMEOUT',
        error: data.error || 'High signup traffic right now. Please try again in a moment.',
      })
    }

    const isSuccess =
      data.success === true ||
      data.result === 'success' ||
      data.status === 'success'

    if (isSuccess) {
      return res.status(200).json({
        success: true,
        code: 'REGISTERED',
        emailSent: data.emailSent !== false,
        ...(stats || {}),
      })
    }

    return res.status(502).json({
      success: false,
      code: data.code || 'SIGNUP_FAILED',
      error: data.error || 'Unable to complete registration. Please try again.',
    })
  } catch (err) {
    console.error('Error forwarding beta signup:', err?.message || err)
    return res.status(502).json({
      success: false,
      code: 'UPSTREAM_ERROR',
      error: 'Unable to reach beta registration service. Please try again.',
    })
  }
}
