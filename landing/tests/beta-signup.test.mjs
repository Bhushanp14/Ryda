import test from 'node:test'
import assert from 'node:assert/strict'
import fs from 'node:fs'
import http from 'node:http'
import path from 'node:path'
import vm from 'node:vm'
import { fileURLToPath } from 'node:url'

import statsHandler from '../api/beta-stats.js'
import signupHandler from '../api/beta-signup.js'

const __dirname = path.dirname(fileURLToPath(import.meta.url))
const codeGsPath = path.resolve(__dirname, '../google-apps-script/Code.gs')
const codeGsSource = fs.readFileSync(codeGsPath, 'utf8')

function createMockAppsScriptRuntime() {
  let rows = [['Timestamp', 'Name', 'Email', 'City']]
  let sentEmails = []
  let loggedErrors = []
  let simulateEmailFailure = false
  let simulateHtmlError = false
  let locked = false
  let lockStats = { tryLockCalls: 0, releaseLockCalls: 0, maxConcurrentInsideLock: 0, currentInsideLock: 0 }

  const sheetMock = {
    getLastRow: () => rows.length,
    getDataRange: () => ({
      getValues: () => rows.map((r) => [...r]),
    }),
    appendRow: (row) => {
      assert.equal(locked, true, 'appendRow must happen inside active ScriptLock')
      rows.push([...row])
    },
  }

  const context = vm.createContext({
    Date,
    Math,
    JSON,
    String,
    Number,
    Boolean,
    Array,
    Object,
    RegExp,
    Error,
    console: {
      log: () => {},
      error: (...args) => loggedErrors.push(args.map(String).join(' ')),
    },
    SpreadsheetApp: {
      getActiveSpreadsheet: () => ({
        getActiveSheet: () => sheetMock,
        getSheets: () => [sheetMock],
      }),
      flush: () => {},
    },
    LockService: {
      getScriptLock: () => ({
        tryLock: () => {
          lockStats.tryLockCalls += 1
          if (locked) return false
          locked = true
          lockStats.currentInsideLock += 1
          lockStats.maxConcurrentInsideLock = Math.max(
            lockStats.maxConcurrentInsideLock,
            lockStats.currentInsideLock
          )
          return true
        },
        releaseLock: () => {
          lockStats.releaseLockCalls += 1
          if (locked) {
            locked = false
            lockStats.currentInsideLock -= 1
          }
        },
      }),
    },
    MailApp: {
      sendEmail: (opts) => {
        if (simulateEmailFailure) {
          throw new Error('Mail service quota exceeded')
        }
        sentEmails.push(opts)
      },
    },
    ContentService: {
      MimeType: { JSON: 'application/json' },
      createTextOutput: (txt) => {
        const output = {
          setMimeType: () => output,
          getContent: () => txt,
        }
        return output
      },
    },
  })

  vm.runInContext(codeGsSource, context)

  return {
    reset(seedCount = 0, { includeEmptyRows = false } = {}) {
      rows = [['Timestamp', 'Name', 'Email', 'City']]
      if (includeEmptyRows) {
        rows.push(['', '', '', ''])
      }
      for (let i = 1; i <= seedCount; i++) {
        rows.push([new Date(`2026-12-01T10:00:00Z`), `Rider ${i}`, `rider${i}@example.com`, 'Pune'])
      }
      if (includeEmptyRows) {
        rows.push([null, null, null, null])
      }
      sentEmails = []
      loggedErrors = []
      simulateEmailFailure = false
      simulateHtmlError = false
      locked = false
      lockStats = { tryLockCalls: 0, releaseLockCalls: 0, maxConcurrentInsideLock: 0, currentInsideLock: 0 }
    },
    setSimulateEmailFailure(val) {
      simulateEmailFailure = val
    },
    setSimulateHtmlError(val) {
      simulateHtmlError = val
    },
    getDataRowCount() {
      return rows
        .slice(1)
        .filter((r) => r.some((cell) => String(cell ?? '').trim() !== '')).length
    },
    getRows() {
      return rows
    },
    getSentEmails() {
      return sentEmails
    },
    getLoggedErrors() {
      return loggedErrors
    },
    getLockStats() {
      return lockStats
    },
    isLocked() {
      return locked
    },
    invokeGet(queryParams = {}) {
      if (simulateHtmlError) {
        return '<!DOCTYPE html><html><body>Script function not found: doGet</body></html>'
      }
      const res = context.doGet({ parameter: queryParams })
      return res.getContent()
    },
    invokePost(rawBody) {
      if (simulateHtmlError) {
        return '<!DOCTYPE html><html><body>Internal Google Error</body></html>'
      }
      const res = context.doPost({ postData: { contents: rawBody } })
      return res.getContent()
    },
  }
}

function attachVercelResponseHelpers(res) {
  const expressLike = {
    setHeader: (k, v) => {
      res.setHeader(k, v)
      return expressLike
    },
    status: (code) => {
      res.statusCode = code
      return expressLike
    },
    json: (payload) => {
      res.setHeader('Content-Type', 'application/json')
      res.end(JSON.stringify(payload))
      return expressLike
    },
  }
  return expressLike
}

async function readRequestBody(req) {
  const chunks = []
  for await (const chunk of req) chunks.push(chunk)
  return Buffer.concat(chunks).toString('utf8')
}

test('RYDA Beta Signup Capacity & Email Automation (Tests A-G)', async (t) => {
  const gas = createMockAppsScriptRuntime()
  const prevUrl = process.env.GOOGLE_APPS_SCRIPT_URL
  const prevViteUrl = process.env.VITE_API_URL

  const server = http.createServer(async (req, res) => {
    const reqUrl = new URL(req.url, 'http://127.0.0.1')

    if (reqUrl.pathname === '/gas') {
      if (req.method === 'GET') {
        const out = gas.invokeGet(Object.fromEntries(reqUrl.searchParams))
        res.statusCode = 200
        res.end(out)
        return
      }
      if (req.method === 'POST') {
        const raw = await readRequestBody(req)
        const out = gas.invokePost(raw)
        res.statusCode = 200
        res.end(out)
        return
      }
    }

    if (reqUrl.pathname === '/api/beta-stats') {
      await statsHandler(req, attachVercelResponseHelpers(res))
      return
    }

    if (reqUrl.pathname === '/api/beta-signup') {
      const raw = await readRequestBody(req)
      try {
        req.body = raw ? JSON.parse(raw) : {}
      } catch {
        req.body = raw
      }
      await signupHandler(req, attachVercelResponseHelpers(res))
      return
    }

    res.statusCode = 404
    res.end('Not found')
  })

  await new Promise((resolve) => server.listen(0, '127.0.0.1', resolve))
  const { port } = server.address()
  const baseUrl = `http://127.0.0.1:${port}`
  process.env.GOOGLE_APPS_SCRIPT_URL = `${baseUrl}/gas`
  delete process.env.VITE_API_URL

  t.after(async () => {
    await new Promise((resolve) => server.close(resolve))
    if (prevUrl !== undefined) process.env.GOOGLE_APPS_SCRIPT_URL = prevUrl
    else delete process.env.GOOGLE_APPS_SCRIPT_URL
    if (prevViteUrl !== undefined) process.env.VITE_API_URL = prevViteUrl
  })

  await t.test('Test A: Normal registration (63 -> 64) ignoring header & empty rows + no PII leak', async () => {
    gas.reset(63, { includeEmptyRows: true })

    const statsRes = await fetch(`${baseUrl}/api/beta-stats`)
    assert.equal(statsRes.status, 200)
    const stats = await statsRes.json()
    assert.deepEqual(stats, {
      success: true,
      registeredCount: 63,
      capacity: 100,
      remainingSpots: 37,
      isFull: false,
    })
    assert.equal(JSON.stringify(stats).includes('rider1@example.com'), false)

    const postRes = await fetch(`${baseUrl}/api/beta-signup`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        name: '  Aarav   Kulkarni ',
        email: 'aarav.rx@example.com',
        city: 'Pune',
      }),
    })
    assert.equal(postRes.status, 200)
    const postBody = await postRes.json()
    assert.equal(postBody.success, true)
    assert.equal(postBody.code, 'REGISTERED')
    assert.equal(postBody.registeredCount, 64)
    assert.equal(postBody.remainingSpots, 36)
    assert.equal(postBody.isFull, false)
    assert.equal(postBody.emailSent, true)

    assert.equal(gas.getDataRowCount(), 64)
    assert.equal(gas.getSentEmails().length, 1)
    const mail = gas.getSentEmails()[0]
    assert.equal(mail.to, 'aarav.rx@example.com')
    assert.equal(mail.subject, "You're on the RYDA Beta List! \uD83C\uDFCD\uFE0F")
    assert.match(mail.body, /Hey Aarav Kulkarni,/)
    assert.match(mail.body, /Team RYDA/)
    assert.match(mail.htmlBody, /#FF6B35/)
    assert.match(mail.htmlBody, /#0B0E14/)
    assert.equal(gas.isLocked(), false)

    // Subsequent GET reflects live sheet state (Test G style check)
    const statsAfter = await (await fetch(`${baseUrl}/api/beta-stats`)).json()
    assert.equal(statsAfter.registeredCount, 64)
    assert.equal(statsAfter.remainingSpots, 36)
  })

  await t.test('Test B: Last available slot (99 -> 100) succeeds & flips isFull=true', async () => {
    gas.reset(99)

    const postRes = await fetch(`${baseUrl}/api/beta-signup`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        name: 'Vikram Singh',
        email: 'vikram100@example.com',
        city: 'Mumbai',
      }),
    })
    assert.equal(postRes.status, 200)
    const body = await postRes.json()
    assert.equal(body.success, true)
    assert.equal(body.registeredCount, 100)
    assert.equal(body.remainingSpots, 0)
    assert.equal(body.isFull, true)
    assert.equal(gas.getDataRowCount(), 100)
    assert.equal(gas.getSentEmails().length, 1)

    const statsAfter = await (await fetch(`${baseUrl}/api/beta-stats`)).json()
    assert.deepEqual(statsAfter, {
      success: true,
      registeredCount: 100,
      capacity: 100,
      remainingSpots: 0,
      isFull: true,
    })
  })

  await t.test('Test C: Full capacity (100) rejects direct API POST with 409 FULL', async () => {
    gas.reset(100)

    const postRes = await fetch(`${baseUrl}/api/beta-signup`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        name: 'Late Rider',
        email: 'late@example.com',
        city: 'Delhi',
      }),
    })
    assert.equal(postRes.status, 409)
    const body = await postRes.json()
    assert.equal(body.success, false)
    assert.equal(body.code, 'FULL')
    assert.equal(body.isFull, true)
    assert.equal(body.remainingSpots, 0)
    assert.equal(gas.getDataRowCount(), 100)
    assert.equal(gas.getSentEmails().length, 0)
  })

  await t.test('Test D: Duplicate email check is case-insensitive & trimmed; no duplicate row or mail', async () => {
    gas.reset(50)

    const postRes = await fetch(`${baseUrl}/api/beta-signup`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        name: 'Duplicate Attempt',
        email: '  RIDER25@EXAMPLE.COM  ',
        city: 'Bengaluru',
      }),
    })
    assert.equal(postRes.status, 409)
    const body = await postRes.json()
    assert.equal(body.success, false)
    assert.equal(body.code, 'DUPLICATE_EMAIL')
    assert.equal(body.registeredCount, 50)
    assert.equal(gas.getDataRowCount(), 50)
    assert.equal(gas.getSentEmails().length, 0)
  })

  await t.test('Test E: Simultaneous registrations when 1 slot remains (99) allow strictly 1 success', async () => {
    gas.reset(99)

    const [res1, res2] = await Promise.all([
      fetch(`${baseUrl}/api/beta-signup`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ name: 'Racer 1', email: 'racer1@example.com', city: 'Pune' }),
      }),
      fetch(`${baseUrl}/api/beta-signup`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ name: 'Racer 2', email: 'racer2@example.com', city: 'Goa' }),
      }),
    ])

    const b1 = await res1.json()
    const b2 = await res2.json()
    const statuses = [res1.status, res2.status].sort((a, b) => a - b)

    assert.deepEqual(statuses, [200, 409])
    assert.equal([b1, b2].filter((x) => x.success).length, 1)
    assert.equal([b1, b2].filter((x) => x.code === 'FULL').length, 1)
    assert.equal(gas.getDataRowCount(), 100)
    assert.equal(gas.getSentEmails().length, 1)
    assert.equal(gas.getLockStats().tryLockCalls, 2)
    assert.equal(gas.getLockStats().releaseLockCalls, 2)
    assert.equal(gas.getLockStats().maxConcurrentInsideLock, 1)
    assert.equal(gas.isLocked(), false)
  })

  await t.test('Test F: Email failure does not fail registration and retry creates no duplicate row', async () => {
    gas.reset(50)
    gas.setSimulateEmailFailure(true)

    const firstRes = await fetch(`${baseUrl}/api/beta-signup`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        name: 'Meera Nair',
        email: 'meera@example.com',
        city: 'Kochi',
      }),
    })
    assert.equal(firstRes.status, 200)
    const firstBody = await firstRes.json()
    assert.equal(firstBody.success, true)
    assert.equal(firstBody.code, 'REGISTERED')
    assert.equal(firstBody.emailSent, false)
    assert.equal(firstBody.registeredCount, 51)
    assert.equal(gas.getDataRowCount(), 51)
    assert.equal(gas.getSentEmails().length, 0)
    assert.equal(gas.getLoggedErrors().length, 1)

    // Retry with same email even after email recovers -> rejected as duplicate
    gas.setSimulateEmailFailure(false)
    const retryRes = await fetch(`${baseUrl}/api/beta-signup`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        name: 'Meera Nair',
        email: 'meera@example.com',
        city: 'Kochi',
      }),
    })
    assert.equal(retryRes.status, 409)
    const retryBody = await retryRes.json()
    assert.equal(retryBody.code, 'DUPLICATE_EMAIL')
    assert.equal(gas.getDataRowCount(), 51)
    assert.equal(gas.getSentEmails().length, 0)
  })

  await t.test('Security & validation: invalid input, wrong HTTP methods, and safe upstream errors', async () => {
    const badInputRes = await fetch(`${baseUrl}/api/beta-signup`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ name: '   ', email: 'not-an-email', city: '' }),
    })
    assert.equal(badInputRes.status, 400)

    const wrongMethodStats = await fetch(`${baseUrl}/api/beta-stats`, { method: 'POST' })
    assert.equal(wrongMethodStats.status, 405)

    const wrongMethodSignup = await fetch(`${baseUrl}/api/beta-signup`, { method: 'GET' })
    assert.equal(wrongMethodSignup.status, 405)

    gas.setSimulateHtmlError(true)
    const upstreamErrStats = await fetch(`${baseUrl}/api/beta-stats`)
    assert.equal(upstreamErrStats.status, 502)
    const errText = await upstreamErrStats.text()
    assert.equal(errText.includes('script.google'), false)
    assert.equal(errText.includes('/gas'), false)
    assert.equal(errText.includes('<!DOCTYPE'), false)
  })
})
