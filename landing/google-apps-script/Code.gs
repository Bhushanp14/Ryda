/**
 * RYDA Beta Signup & Capacity Manager — Google Apps Script Web App
 *
 * Spreadsheet columns: Timestamp | Name | Email | City
 * Capacity: 100 initial beta testers
 */

var RYDA_BETA_CAPACITY = 100;
var LOCK_TIMEOUT_MS = 15000;
var EMAIL_REGEX = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

/**
 * Handles GET requests for public beta capacity statistics.
 * Never returns personal information (names, emails, cities, timestamps).
 */
function doGet(e) {
  try {
    var sheet = getBetaSheet_();
    var snapshot = readSheetSnapshot_(sheet);

    return jsonResponse_({
      success: true,
      registeredCount: snapshot.registeredCount,
      capacity: RYDA_BETA_CAPACITY,
      remainingSpots: snapshot.remainingSpots,
      isFull: snapshot.isFull,
    });
  } catch (err) {
    console.error('doGet error:', err);
    return jsonResponse_({
      success: false,
      code: 'SERVER_ERROR',
      error: 'Unable to fetch beta registration statistics.',
    });
  }
}

/**
 * Handles POST requests for new beta registrations (and optional stats action).
 * Protects count check, duplicate check, and insertion with ScriptLock.
 */
function doPost(e) {
  var body;
  try {
    var raw = e && e.postData && e.postData.contents ? e.postData.contents : '{}';
    body = JSON.parse(raw);
  } catch (parseErr) {
    return jsonResponse_({
      success: false,
      code: 'INVALID_JSON',
      error: 'Invalid request payload.',
    });
  }

  if (body && body.action === 'stats') {
    return doGet(e);
  }

  var cleanName = sanitizeText_(body && body.name, 100);
  var cleanEmail = sanitizeText_(body && body.email, 254);
  var cleanCity = sanitizeText_(body && body.city, 100);

  if (!cleanName || !cleanEmail || !cleanCity || !EMAIL_REGEX.test(cleanEmail)) {
    return jsonResponse_({
      success: false,
      code: 'VALIDATION_ERROR',
      error: 'Please provide a valid name, email address, and city.',
    });
  }

  var lock = LockService.getScriptLock();
  if (!lock.tryLock(LOCK_TIMEOUT_MS)) {
    return jsonResponse_({
      success: false,
      code: 'LOCK_TIMEOUT',
      error: 'High signup traffic right now. Please try again in a few seconds.',
    });
  }

  var inserted = false;
  var updatedCount = 0;
  var updatedRemaining = 0;
  var updatedIsFull = false;

  try {
    var sheet = getBetaSheet_();

    // Ensure header exists on brand-new empty spreadsheets without altering existing sheets
    if (sheet.getLastRow() === 0) {
      sheet.appendRow(['Timestamp', 'Name', 'Email', 'City']);
      SpreadsheetApp.flush();
    }

    var snapshot = readSheetSnapshot_(sheet);
    var normalizedIncomingEmail = cleanEmail.toLowerCase();

    // 1. Duplicate email protection (case-insensitive, trimmed)
    if (snapshot.emailSet[normalizedIncomingEmail]) {
      return jsonResponse_({
        success: false,
        code: 'DUPLICATE_EMAIL',
        error: 'This email is already on the RYDA beta list.',
        registeredCount: snapshot.registeredCount,
        capacity: RYDA_BETA_CAPACITY,
        remainingSpots: snapshot.remainingSpots,
        isFull: snapshot.isFull,
      });
    }

    // 2. Enforce hard capacity limit inside lock before inserting
    if (snapshot.registeredCount >= RYDA_BETA_CAPACITY) {
      return jsonResponse_({
        success: false,
        code: 'FULL',
        error: "We've reached our initial 100 beta tester limit.",
        registeredCount: snapshot.registeredCount,
        capacity: RYDA_BETA_CAPACITY,
        remainingSpots: 0,
        isFull: true,
      });
    }

    // 3. Insert new registration row preserving existing [Timestamp, Name, Email, City] layout
    sheet.appendRow([new Date(), cleanName, cleanEmail, cleanCity]);
    SpreadsheetApp.flush();
    inserted = true;

    updatedCount = snapshot.registeredCount + 1;
    updatedRemaining = Math.max(0, RYDA_BETA_CAPACITY - updatedCount);
    updatedIsFull = updatedCount >= RYDA_BETA_CAPACITY;
  } catch (writeErr) {
    console.error('doPost write error:', writeErr);
    return jsonResponse_({
      success: false,
      code: 'WRITE_ERROR',
      error: 'Unable to record your beta registration. Please try again.',
    });
  } finally {
    lock.releaseLock();
  }

  // 4. Send confirmation email strictly AFTER successful sheet insertion and lock release.
  // An email error must never fail or roll back a successful sheet registration.
  var emailSent = false;
  if (inserted) {
    try {
      sendThankYouEmail_(cleanName, cleanEmail);
      emailSent = true;
    } catch (mailErr) {
      console.error('Confirmation email failed for ' + cleanEmail + ':', mailErr);
      emailSent = false;
    }
  }

  return jsonResponse_({
    success: true,
    code: 'REGISTERED',
    registeredCount: updatedCount,
    capacity: RYDA_BETA_CAPACITY,
    remainingSpots: updatedRemaining,
    isFull: updatedIsFull,
    emailSent: emailSent,
  });
}

function getBetaSheet_() {
  var ss = SpreadsheetApp.getActiveSpreadsheet();
  if (!ss) {
    throw new Error('Active spreadsheet not found.');
  }
  return ss.getActiveSheet() || ss.getSheets()[0];
}

function readSheetSnapshot_(sheet) {
  var lastRow = sheet.getLastRow();
  var emailSet = {};

  if (lastRow === 0) {
    return {
      registeredCount: 0,
      remainingSpots: RYDA_BETA_CAPACITY,
      isFull: false,
      emailSet: emailSet,
    };
  }

  var values = sheet.getDataRange().getValues();
  if (!values || values.length === 0) {
    return {
      registeredCount: 0,
      remainingSpots: RYDA_BETA_CAPACITY,
      isFull: false,
      emailSet: emailSet,
    };
  }

  var firstRow = values[0];
  var hasHeader = firstRow.some(function (cell) {
    return /^(timestamp|name|email|city)$/i.test(String(cell || '').trim());
  });

  var emailColIdx = 2; // Default [Timestamp, Name, Email, City]
  if (hasHeader) {
    for (var col = 0; col < firstRow.length; col++) {
      if (/^email$/i.test(String(firstRow[col] || '').trim())) {
        emailColIdx = col;
        break;
      }
    }
  }

  var startIdx = hasHeader ? 1 : 0;
  var registeredCount = 0;

  for (var r = startIdx; r < values.length; r++) {
    var row = values[r];
    var isNonEmpty = false;
    for (var c = 0; c < row.length; c++) {
      if (String(row[c] || '').trim() !== '') {
        isNonEmpty = true;
        break;
      }
    }
    if (!isNonEmpty) {
      continue;
    }

    registeredCount += 1;

    var rowEmail = String(row[emailColIdx] || '').trim().toLowerCase();
    if (rowEmail) {
      emailSet[rowEmail] = true;
    }
  }

  var remainingSpots = Math.max(0, RYDA_BETA_CAPACITY - registeredCount);
  var isFull = registeredCount >= RYDA_BETA_CAPACITY;

  return {
    registeredCount: registeredCount,
    remainingSpots: remainingSpots,
    isFull: isFull,
    emailSet: emailSet,
  };
}

function sendThankYouEmail_(name, email) {
  var subject = "You're on the RYDA Beta List! \uD83C\uDFCD\uFE0F";
  var safeName = escapeHtml_(name);

  var plainBody = [
    'Hey ' + name + ',',
    '',
    'Thanks for signing up for the RYDA Beta!',
    '',
    "We're excited to have you join us on this journey.",
    '',
    "RYDA is being built to make motorcycle riding more connected, trackable and enjoyable. We're currently working on getting the app ready for beta testing.",
    '',
    "What's next?",
    '',
    "We'll send you an email as soon as RYDA is available for beta testing, along with instructions on how to get started.",
    '',
    'Until then, stay tuned and keep riding!',
    '',
    'See you on the road.',
    '',
    'Team RYDA',
  ].join('\n');

  var htmlBody = [
    '<!DOCTYPE html>',
    '<html lang="en">',
    '<head><meta charset="UTF-8"><meta name="viewport" content="width=device-width,initial-scale=1.0"></head>',
    '<body style="margin:0;padding:0;background-color:#0B0E14;font-family:-apple-system,BlinkMacSystemFont,\'Segoe UI\',Roboto,Helvetica,Arial,sans-serif;color:#F2F4F8;">',
    '  <table role="presentation" width="100%" cellspacing="0" cellpadding="0" style="background-color:#0B0E14;padding:32px 16px;">',
    '    <tr>',
    '      <td align="center">',
    '        <table role="presentation" width="100%" cellspacing="0" cellpadding="0" style="max-width:560px;background-color:#14171E;border:1px solid #2A2E39;border-radius:16px;overflow:hidden;">',
    '          <tr>',
    '            <td style="height:4px;background-color:#FF6B35;font-size:0;line-height:0;">&nbsp;</td>',
    '          </tr>',
    '          <tr>',
    '            <td style="padding:28px 28px 24px 28px;">',
    '              <div style="display:inline-block;background-color:#FF6B35;color:#0B0E14;font-weight:800;font-size:12px;letter-spacing:1.4px;padding:6px 10px;border-radius:6px;margin-bottom:20px;">RYDA BETA</div>',
    '              <p style="margin:0 0 16px 0;font-size:17px;line-height:1.5;color:#FFFFFF;font-weight:600;">Hey ' + safeName + ',</p>',
    '              <p style="margin:0 0 14px 0;font-size:15px;line-height:1.65;color:#E2E6EE;">Thanks for signing up for the RYDA Beta!</p>',
    '              <p style="margin:0 0 14px 0;font-size:15px;line-height:1.65;color:#E2E6EE;">We\'re excited to have you join us on this journey.</p>',
    '              <p style="margin:0 0 22px 0;font-size:15px;line-height:1.65;color:#B8C0CE;">RYDA is being built to make motorcycle riding more connected, trackable and enjoyable. We\'re currently working on getting the app ready for beta testing.</p>',
    '              <div style="background-color:#0D0F14;border:1px solid #2A2E39;border-left:3px solid #FF6B35;border-radius:10px;padding:16px 18px;margin-bottom:22px;">',
    '                <p style="margin:0 0 8px 0;font-size:14px;font-weight:700;color:#FF6B35;letter-spacing:0.3px;">What\'s next?</p>',
    '                <p style="margin:0;font-size:14px;line-height:1.6;color:#E2E6EE;">We\'ll send you an email as soon as RYDA is available for beta testing, along with instructions on how to get started.</p>',
    '              </div>',
    '              <p style="margin:0 0 12px 0;font-size:15px;line-height:1.65;color:#E2E6EE;">Until then, stay tuned and keep riding!</p>',
    '              <p style="margin:0 0 18px 0;font-size:15px;line-height:1.65;color:#E2E6EE;">See you on the road.</p>',
    '              <p style="margin:0;font-size:15px;font-weight:700;color:#FFFFFF;">Team RYDA</p>',
    '            </td>',
    '          </tr>',
    '          <tr>',
    '            <td style="padding:14px 28px;border-top:1px solid #2A2E39;background-color:#0D0F14;font-size:12px;color:#8690A2;">',
    '              You received this email because you registered for the RYDA Android Beta.',
    '            </td>',
    '          </tr>',
    '        </table>',
    '      </td>',
    '    </tr>',
    '  </table>',
    '</body>',
    '</html>',
  ].join('\n');

  MailApp.sendEmail({
    to: email,
    subject: subject,
    body: plainBody,
    htmlBody: htmlBody,
    name: 'Team RYDA',
  });
}

function sanitizeText_(value, maxLen) {
  if (typeof value !== 'string') return '';
  return value.trim().replace(/\s+/g, ' ').slice(0, maxLen);
}

function escapeHtml_(str) {
  return String(str || '')
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&#39;');
}

function jsonResponse_(payload) {
  return ContentService.createTextOutput(JSON.stringify(payload)).setMimeType(
    ContentService.MimeType.JSON
  );
}
