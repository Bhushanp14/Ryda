export default async function handler(req, res) {
  if (req.method !== 'POST') {
    res.setHeader('Allow', ['POST'])
    return res.status(405).json({ error: `Method ${req.method} Not Allowed` })
  }

  const { name, email, city } = req.body || {}

  if (!name || !email || !city) {
    return res.status(400).json({ error: 'Missing required fields (name, email, city).' })
  }

  const appsScriptUrl = process.env.GOOGLE_APPS_SCRIPT_URL || process.env.VITE_API_URL

  if (!appsScriptUrl) {
    console.error('GOOGLE_APPS_SCRIPT_URL environment variable is not configured.')
    return res.status(500).json({ error: 'Server configuration error: Google Apps Script URL missing.' })
  }

  try {
    const response = await fetch(appsScriptUrl, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify({ name, email, city }),
    })

    const text = await response.text()
    let data = {}
    try {
      data = JSON.parse(text)
    } catch {
      data = { raw: text }
    }

    if (response.ok) {
      return res.status(200).json({ success: true, result: data })
    } else {
      return res.status(500).json({ error: 'Failed to insert into Google Sheets.', details: data })
    }
  } catch (err) {
    console.error('Error forwarding to Google Apps Script:', err)
    return res.status(500).json({ error: 'Internal server error while submitting beta signup.' })
  }
}
