import { getAppsScriptUrl, sanitizeField } from './_beta-utils.js'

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

  const category = sanitizeField(body.category, 80) || 'General'
  const whatTried = sanitizeField(body.whatTried, 300)
  const whatHappened = sanitizeField(body.whatHappened, 1500)
  const deviceModel = sanitizeField(body.deviceModel, 100)
  const contact = sanitizeField(body.contact, 150)
  const appVersion = sanitizeField(body.appVersion, 40)

  if (!whatTried || !whatHappened) {
    return res.status(400).json({
      success: false,
      code: 'VALIDATION_ERROR',
      error: 'Please describe what you were trying to do and what happened.',
    })
  }

  const webhookUrl = process.env.FEEDBACK_WEBHOOK_URL || getAppsScriptUrl()
  if (webhookUrl) {
    try {
      await fetch(webhookUrl, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          action: 'feedback',
          category,
          whatTried,
          whatHappened,
          deviceModel,
          contact,
          appVersion,
          submittedAt: new Date().toISOString(),
        }),
      })
    } catch (err) {
      console.error('Feedback webhook forward failed:', err)
    }
  } else {
    console.info('Beta feedback received (no webhook configured):', {
      category,
      whatTried,
      whatHappened,
      deviceModel,
      appVersion,
    })
  }

  return res.status(200).json({ success: true })
}
